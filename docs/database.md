# Database

PostgreSQL 16. Gli script sono in [`db/`](../db) e vengono eseguiti in ordine alfabetico al primo avvio del container: `01_schema.sql` (tabelle), `02_trigger.sql` (regole di business), `03_dati.sql` (dati demo).

## Diagramma ER

```mermaid
erDiagram
    UTENTI ||--o{ ABBONAMENTI : "sottoscrive (cliente)"
    UTENTI ||--o{ BIGLIETTI : "acquista"
    UTENTI ||--o{ BIGLIETTI : "è titolare"
    STADI ||--|{ SETTORI : contiene
    STADI ||--o{ EVENTI : ospita
    SETTORI ||--o{ ABBONAMENTI : "per settore"
    SETTORI ||--o{ BIGLIETTI : "per settore"
    EVENTI ||--o{ FASIVENDITA : "ha"
    EVENTI ||--o{ BIGLIETTI : "ha"

    UTENTI { int id_utente PK
        string username UK
        string password_hash
        string nome
        string cognome
        string email UK
        string codice_fiscale UK
        enum ruolo "CLIENTE | GESTORE" }
    STADI { int id_stadio PK
        string nome
        string citta
        string indirizzo }
    SETTORI { int id_settore PK
        int id_stadio FK
        string nome_settore
        int capienza_massima }
    EVENTI { int id_evento PK
        int id_stadio FK
        string nome_evento
        timestamp data_ora
        string stagione
        decimal prezzo_biglietto_base }
    FASIVENDITA { int id_fase PK
        int id_evento FK
        enum tipo_fase "PRELAZIONE_ABBONATI | VENDITA_LIBERA"
        timestamp data_inizio
        timestamp data_fine }
    ABBONAMENTI { int id_abbonamento PK
        int id_cliente FK
        int id_settore FK
        string stagione }
    BIGLIETTI { int id_biglietto PK
        int id_evento FK
        int id_settore FK
        int id_acquirente FK
        int id_titolare FK
        decimal prezzo_finale
        timestamp data_acquisto }
```

## Tabelle

| Tabella | Ruolo | Vincoli notevoli |
|---|---|---|
| `Utenti` | clienti e gestori (generalizzazione con attributo `ruolo`) | `username`, `email`, `codice_fiscale` univoci; password salvata come hash bcrypt |
| `Stadi` | stadi | – |
| `Settori` | settori di uno stadio | `capienza_massima > 0`; nome univoco dentro lo stadio; cancellando lo stadio si cancellano i settori |
| `Eventi` | partite/eventi | `prezzo_biglietto_base >= 0`; uno stadio con eventi non si può eliminare |
| `FasiVendita` | finestre di vendita di un evento | `data_fine > data_inizio` |
| `Abbonamenti` | abbonamento di un cliente a un settore per una stagione | univoco per (cliente, settore, stagione) |
| `Biglietti` | biglietti venduti | distingue `id_acquirente` (chi paga) da `id_titolare` (chi ne usufruisce) |

## Trigger e funzioni (`02_trigger.sql`)

| Oggetto | Quando scatta | Cosa controlla |
|---|---|---|
| `trg_before_insert_update_abbonamento` → `verifica_ruolo_cliente_abbonato()` | prima di inserire/modificare un abbonamento | l'utente deve avere ruolo `CLIENTE` |
| `check_capienza_residua(evento, settore)` | funzione richiamabile | capienza massima − abbonati della stagione − biglietti già venduti per quell'evento |
| `trg_before_insert_biglietto` → `verifica_acquisto_biglietto()` | prima di inserire un biglietto | 1) capienza residua > 0; 2) esiste una fase di vendita attiva (`NOW()` tra inizio e fine); 3) in `PRELAZIONE_ABBONATI` l'acquirente deve essere abbonato; 4) un abbonato può comprare al massimo **1** biglietto per altri per evento |

Un acquirente è "abbonato" per un evento se ha un abbonamento, per la stessa stagione dell'evento, a un settore dello stadio dell'evento.

Le violazioni sollevano un'eccezione SQL con un messaggio leggibile, che l'app mostra all'utente.

## Dati demo (`03_dati.sql`)
4 utenti fittizi, uno stadio con 3 settori, un abbonamento (`carlo_bianchi`, Curva B) e un evento con due fasi. Le date sono calcolate a partire da `now()` al momento del caricamento, quindi la demo funziona sempre; la stagione è `anno corrente/anno successivo`.

## Accesso da riga di comando
```bash
make psql
```
```sql
select * from eventi;
select check_capienza_residua(1, 1);
```

# Biglietteria – Sistema di biglietteria per eventi sportivi

Progetto realizzato per il corso di **Programmazione Orientata agli Oggetti (OOP)** all'università, con una parte di database relazionale (PostgreSQL).

Applicazione desktop Java (Swing) per la gestione di stadi, settori, eventi, fasi di vendita, abbonamenti e biglietti, con due ruoli: **gestore** e **cliente**.

## Architettura
Pattern a livelli: `model` (entità), `dao` (accesso ai dati via JDBC), `controller` (logica applicativa), `gui` (Swing). Password salvate con hash bcrypt; logica di integrità (es. capienza dei settori) con trigger PostgreSQL.

## Requisiti
- JDK 17+ e Maven
- Podman (con `podman-compose`) oppure Docker con Compose

## Avvio rapido
```bash
make up     # PostgreSQL in container, con schema, trigger e dati demo
make run    # avvia l'app Swing (DB su localhost:5432)
```
Altri comandi: `make psql`, `make reset` (ricrea il DB da zero), `make down`.
Con Docker: `make COMPOSE="docker compose" up`.

## Configurazione
Variabili d'ambiente (valori di default tra parentesi), lette sia da `compose.yaml` sia dall'app:

| Variabile | Default |
|---|---|
| `DB_USER` | `biglietteria` |
| `DB_PASSWORD` | `biglietteria` nel Makefile (vuota se avvii l'app senza `make`) |
| `DB_PORT` | `5432` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/ticketing` |

Il database è esposto solo su `127.0.0.1`. Usa una password diversa se lo esponi altrove.

## Struttura
```
db/        schema, trigger e dati demo (01_, 02_, 03_: ordine di esecuzione)
src/       codice Java (model, dao, controller, gui)
compose.yaml  PostgreSQL
Makefile      scorciatoie
```
Utenti demo: `admin_gestore` (gestore), `carlo_bianchi`, `luca_verdi`, `anna_esposito` (clienti). Password `123456`; sono solo dati di esempio.

## Licenza
MIT

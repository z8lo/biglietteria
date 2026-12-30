# Guida d'uso

Per l'installazione vedi il [README](../README.md). Password degli utenti demo: `123456`.

## Accesso

![Selezione ruolo](img/01-selezione-ruolo.png)

Scegli **Accedi come cliente** o **Accedi come gestore**. Nella finestra successiva:
- scheda **Login**: username e password, poi *Accedi*;
- scheda **Registrazione**: username, password (con conferma), nome, cognome, email e codice fiscale, poi *Registrati*. Username, email e codice fiscale devono essere unici.
- *← Indietro* torna alla scelta del ruolo.

![Login](img/02-login.png)

Dal menu **File → Logout** si torna alla schermata iniziale.

## Cliente

### Eventi Disponibili
![Eventi](img/10-cliente-eventi.png)

Elenca gli eventi con una fase di vendita attiva: nome, data, stadio, prezzo base e fase corrente. Seleziona una riga e usa:
- **Acquista Biglietto**: scegli il settore dall'elenco (se è pieno, l'app lo segnala); il biglietto costa il prezzo base dell'evento.
- **Acquista per Terzi**: chiede l'**email** del destinatario (deve essere un cliente registrato), poi il settore. Il biglietto risulta acquistato da te e intestato a lui.
- **Aggiorna**: ricarica la lista.

Regole: in *PRELAZIONE_ABBONATI* possono comprare solo gli abbonati; in *VENDITA_LIBERA* tutti. Un abbonato può acquistare per altri al massimo **un** biglietto per evento. Se una regola è violata compare un messaggio di errore.

### I Miei Abbonamenti
![Abbonamenti](img/11-cliente-abbonamenti.png)

Elenca i tuoi abbonamenti. **Nuovo Abbonamento** apre la finestra in cui scegli lo stadio, il settore e la stagione (es. `2026/2027`) e vedi i posti ancora disponibili; **Sottoscrivi Abbonamento** conferma, **Cancella Abbonamento** rimuove quello selezionato. L'abbonamento occupa un posto nel settore per tutta la stagione e dà accesso alla prelazione.

### Storico Ordini
![Storico](img/12-cliente-storico.png)

Due schede: **Biglietti Acquistati** (quelli che hai pagato tu, anche per altri) e **Biglietti Ricevuti** (quelli acquistati da altri a tuo nome). *Aggiorna Storico* ricarica.

## Gestore

### Gestione Stadi
![Stadi](img/20-gestore-stadi.png)

A sinistra gli stadi, a destra i settori dello stadio selezionato (selezionane uno per vederli). **Nuovo / Modifica / Elimina** per stadi (nome, città, indirizzo) e per settori (nome e capienza massima, maggiore di zero). Eliminare uno stadio elimina anche i suoi settori; non è possibile se ha eventi.

### Gestione Eventi
![Eventi gestore](img/21-gestore-eventi.png)

**Nuovo Evento** apre il dialog con nome, stadio, data e ora (formato `yyyy-MM-dd HH:mm`), stagione (es. `2026/2027`) e prezzo base. Le fasi di vendita si aggiungono poi nella scheda dedicata. **Modifica** ed **Elimina** agiscono sulla riga selezionata (eliminando un evento si eliminano le sue fasi e i suoi biglietti).

### Fasi di Vendita
![Fasi](img/22-gestore-fasi.png)

La tabella mostra le fasi di tutti gli eventi. **Nuova Fase** chiede prima l'evento, poi tipo (*prelazione abbonati* o *vendita libera*), data di inizio e di fine (formato `dd/MM/yyyy HH:mm`; la fine deve seguire l'inizio). Solo la fase attiva *adesso* consente gli acquisti.

## Scenario d'esempio completo
1. Come `admin_gestore`: crea uno stadio e un settore, poi un evento e, dalla scheda *Fasi di Vendita*, le due fasi (prelazione e vendita libera).
2. Come cliente nuovo (*Registrazione*): sottoscrivi un abbonamento al settore per la stagione dell'evento.
3. Durante la prelazione compra un biglietto; prova `Acquista per Terzi` indicando l'email di un altro cliente.
4. Controlla *Storico Ordini*, poi accedi come l'altro cliente e guarda *Biglietti Ricevuti*.

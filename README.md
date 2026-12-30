# Biglietteria – Sistema di biglietteria per eventi sportivi

Progetto realizzato per il corso di **Programmazione Orientata agli Oggetti (OOP)** all'università, con una parte di database relazionale (PostgreSQL).

Applicazione desktop Java (Swing) per gestire stadi, settori, eventi, fasi di vendita, abbonamenti e biglietti, con due ruoli: **gestore** e **cliente**.

| Selezione ruolo | Cliente – eventi | Gestore – eventi |
|---|---|---|
| ![](docs/img/01-selezione-ruolo.png) | ![](docs/img/10-cliente-eventi.png) | ![](docs/img/21-gestore-eventi.png) |

## Indice
1. [Cosa fa](#cosa-fa)
2. [Setup passo passo (da zero)](#setup-passo-passo-da-zero)
3. [Primo avvio e utenti demo](#primo-avvio-e-utenti-demo)
4. [Comandi utili](#comandi-utili)
5. [Configurazione](#configurazione)
6. [Problemi comuni](#problemi-comuni)
7. [Test](#test)
8. [Struttura del progetto](#struttura-del-progetto)
9. [Documentazione](#documentazione)

## Cosa fa

**Cliente**
- si registra e fa login;
- vede gli eventi con una fase di vendita attiva (prezzo, stadio, fase corrente);
- **acquista un biglietto** per sé scegliendo il settore;
- **acquista un biglietto per un'altra persona** indicandone l'email (deve essere un cliente registrato);
- sottoscrive o cancella un **abbonamento** per settore e stagione;
- consulta lo **storico**: biglietti acquistati e biglietti ricevuti da altri.

**Gestore**
- crea, modifica ed elimina **stadi** e i loro **settori** (con capienza);
- crea, modifica ed elimina **eventi** (nome, stadio, data, stagione, prezzo base);
- definisce le **fasi di vendita** di ogni evento (prelazione abbonati / vendita libera).

**Regole di business**, applicate dal database con trigger (vedi [docs/database.md](docs/database.md)):
- solo i clienti possono abbonarsi;
- non si vende oltre la capienza del settore (gli abbonati occupano un posto per tutta la stagione);
- si compra solo se c'è una fase di vendita attiva;
- nella fase **prelazione abbonati** comprano solo gli abbonati; poi c'è la **vendita libera**;
- un abbonato può comprare al massimo **un biglietto aggiuntivo per un'altra persona** per ogni evento.

La guida d'uso completa è in [docs/funzionalita.md](docs/funzionalita.md).

## Setup passo passo (da zero)

Servono tre cose: **Java**, **Maven** (compila e lancia l'app) e **Podman o Docker** (fa girare PostgreSQL senza installarlo). Se `git` e `make` non li hai, installali allo stesso modo.

### 1. Installa i programmi

**Linux (Debian/Ubuntu)**
```bash
sudo apt install git make openjdk-17-jdk maven podman podman-compose
```
**Linux (Arch)**
```bash
sudo pacman -S git make jdk17-openjdk maven podman podman-compose
```
**macOS** (con [Homebrew](https://brew.sh))
```bash
brew install git make openjdk@17 maven podman podman-compose
podman machine init && podman machine start
```
**Windows**: il modo più semplice è usare [WSL2](https://learn.microsoft.com/windows/wsl/install) con Ubuntu e seguire le istruzioni Linux. In alternativa installa JDK 17, Maven e Docker Desktop e usa i comandi della sezione [senza make](#senza-make).

Controlla che funzioni:
```bash
java -version      # deve mostrare 17 o superiore
mvn -version
podman --version   # oppure: docker --version
```
Se usi **Docker** invece di Podman, aggiungi `COMPOSE="docker compose"` a ogni comando `make` (es. `make COMPOSE="docker compose" up`).

### 2. Scarica il progetto
```bash
git clone https://github.com/z8lo/biglietteria.git
cd biglietteria
```

### 3. Avvia il database
```bash
make up
```
Scarica PostgreSQL, lo avvia in un container e al primo avvio carica da solo schema, trigger e dati demo (cartella [db/](db)). Aspetta qualche secondo, poi puoi controllare:
```bash
make psql
```
e nella shell SQL scrivere `select username, ruolo from utenti;` (devono comparire 4 utenti). Esci con `\q`.

### 4. Avvia l'applicazione
```bash
make run
```
Si apre la finestra di selezione ruolo. Nella prima compilazione Maven scarica le dipendenze: serve internet e ci vuole un minuto.

### Senza make
```bash
podman-compose up -d db          # (o: docker compose up -d db)
export DB_PASSWORD=biglietteria  # su Windows PowerShell: $env:DB_PASSWORD="biglietteria"
mvn compile exec:java
```

## Primo avvio e utenti demo

Scegli il ruolo e fai login con uno di questi utenti (password per tutti: `123456`):

| Username | Ruolo | Note |
|---|---|---|
| `admin_gestore` | Gestore | gestisce stadi, eventi, fasi |
| `carlo_bianchi` | Cliente | **abbonato** alla Curva B: può comprare subito |
| `luca_verdi` | Cliente | non abbonato: può comprare solo in vendita libera |
| `anna_esposito` | Cliente | non abbonata |

I dati demo sono **fittizi** e con date relative a "adesso": c'è un evento tra 10 giorni, la prelazione abbonati è attiva ora e la vendita libera parte tra 3 giorni. Per ripartire da zero: `make reset`.

Prova veloce: entra come `carlo_bianchi` → *Eventi Disponibili* → seleziona l'evento → *Acquista Biglietto* → scegli il settore. Poi guarda *Storico Ordini*. Con `luca_verdi` lo stesso acquisto viene rifiutato (prelazione riservata agli abbonati).

## Comandi utili

| Comando | Cosa fa |
|---|---|
| `make up` | avvia PostgreSQL (carica schema e demo al primo avvio) |
| `make run` | avvia l'app (avvia prima il DB se serve) |
| `make psql` | shell SQL sul database |
| `make test` | esegue i test |
| `make down` | ferma il database (i dati restano) |
| `make reset` | cancella i dati e ricrea il database da zero |

## Configurazione

Variabili d'ambiente, lette da `compose.yaml`, dal Makefile e dall'app:

| Variabile | Default | Significato |
|---|---|---|
| `DB_USER` | `biglietteria` | utente PostgreSQL |
| `DB_PASSWORD` | `biglietteria` (con `make`); vuota se lanci l'app senza | password |
| `DB_PORT` | `5432` | porta esposta sul tuo computer |
| `DB_URL` | `jdbc:postgresql://localhost:5432/ticketing` | URL JDBC usato dall'app |

Il database è raggiungibile solo da `127.0.0.1`. Se cambi `DB_PORT` ricordati di usare lo stesso valore in tutti i comandi: `DB_PORT=5433 make up`, poi `DB_PORT=5433 make run`.

## Problemi comuni

| Sintomo | Soluzione |
|---|---|
| `address already in use` / porta 5432 occupata | hai già un PostgreSQL: usa un'altra porta, `DB_PORT=5433 make up` e `DB_PORT=5433 make run` |
| `Impossibile connettersi al database` | il DB non è partito o la porta/password non coincidono: `podman ps`, poi controlla le variabili |
| `mvn: command not found` | installa Maven (vedi sopra) |
| `make: podman-compose: command not found` | installa `podman-compose` oppure usa Docker con `COMPOSE="docker compose"` |
| Nessun evento disponibile / acquisto rifiutato | le fasi dei dati demo sono relative al momento in cui il DB è stato creato: `make reset` |
| Cambio schema ignorato | gli script in `db/` girano solo a volume vuoto: `make reset` |
| Su Linux senza interfaccia grafica l'app non parte | serve un ambiente desktop (X11/Wayland) |

## Test
```bash
make test
```
I test sono di integrazione: usano il database demo (`make up`). Se il DB non è raggiungibile vengono saltati. Su GitHub li esegue la CI ([.github/workflows/ci.yml](.github/workflows/ci.yml)).

## Struttura del progetto
```
db/             schema, trigger e dati demo (01_, 02_, 03_: ordine di esecuzione)
src/main/java/it/luci/
  model/        entità (Utente, Evento, Stadio, Settore, Biglietto, ...)
  dao/          accesso ai dati con JDBC (interfacce + dao/impl)
  controller/   logica applicativa (Auth, Cliente, Gestore)
  gui/          finestre e dialog Swing
  db/           connessione al database
  exceptions/   eccezioni applicative
src/test/       test di integrazione
docs/           documentazione e screenshot
compose.yaml    PostgreSQL in container
Makefile        scorciatoie
```

## Documentazione
- [docs/funzionalita.md](docs/funzionalita.md) – guida d'uso per ruolo, con screenshot
- [docs/architettura.md](docs/architettura.md) – livelli, classi principali, flussi
- [docs/database.md](docs/database.md) – diagramma ER, tabelle, trigger

## Limiti noti
- Una sola connessione condivisa al database (adatta a un progetto didattico, non a molti utenti).
- La stagione è un testo libero (es. `2026/2027`) e va scritta coerente tra eventi e abbonamenti.
- Interfaccia solo in italiano.

## Licenza
[MIT](LICENSE)

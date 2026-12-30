# Architettura

Applicazione desktop a livelli. Ogni livello conosce solo quello sotto di sé.

```mermaid
flowchart TD
    GUI["gui – finestre Swing (boundary)"] --> CTRL["controller – logica applicativa"]
    CTRL --> DAO["dao – interfacce di accesso ai dati"]
    DAO --> IMPL["dao.impl – JDBC + SQL"]
    IMPL --> DB[("PostgreSQL")]
    CTRL --> MODEL["model – entità"]
    DAO --> MODEL
```

## Package

| Package | Contenuto |
|---|---|
| `model` | classi entità: `Utente` (con enum `TipoRuolo`), `Stadio`, `Settore`, `Evento`, `FaseVendita`, `Abbonamento`, `Biglietto` |
| `dao` | un'interfaccia per entità (`UtenteDAO`, `EventoDAO`, ...) |
| `dao.impl` | implementazioni JDBC con `PreparedStatement` (niente concatenazione SQL) |
| `controller` | `AuthController` (login, registrazione, utente corrente), `ClienteController` (eventi, acquisti, abbonamenti, storico), `GestoreController` (CRUD stadi, settori, eventi, fasi) |
| `gui` | `SelezioneRuoloFrame` → `LoginFrame` → `ClienteMainFrame` / `GestoreMainFrame`, più dialog di modifica |
| `db` | `DatabaseConnection`: singleton con la connessione JDBC, configurata da variabili d'ambiente |
| `exceptions` | `DatabaseException`, `AbbonamentoNotFoundException` |

## Pattern usati
- **DAO**: separa SQL e logica; i controller dipendono dalle interfacce.
- **Controller (MVC semplificato)**: le finestre non fanno query, chiamano i controller.
- **Singleton**: `DatabaseConnection`.
- **Boundary / Control / Entity**: `gui` / `controller` / `model`.

## Diagramma delle classi (semplificato)

```mermaid
classDiagram
    class Utente { id; username; passwordHash; nome; cognome; email; codiceFiscale; ruolo }
    class Stadio { id; nome; citta; indirizzo }
    class Settore { id; idStadio; nome; capienzaMassima }
    class Evento { id; idStadio; nome; dataOra; stagione; prezzoBigliettoBase }
    class FaseVendita { id; idEvento; tipo; dataInizio; dataFine }
    class Abbonamento { id; idCliente; idSettore; stagione }
    class Biglietto { id; idEvento; idSettore; idAcquirente; idTitolare; prezzoFinale }
    Stadio "1" --> "*" Settore
    Stadio "1" --> "*" Evento
    Evento "1" --> "*" FaseVendita
    Evento "1" --> "*" Biglietto
    Settore "1" --> "*" Abbonamento
    Utente "1" --> "*" Abbonamento
    Utente "1" --> "*" Biglietto

    class AuthController
    class ClienteController
    class GestoreController
    AuthController ..> UtenteDAO
    ClienteController ..> EventoDAO
    ClienteController ..> BigliettoDAO
    ClienteController ..> AbbonamentoDAO
    GestoreController ..> StadioDAO
    GestoreController ..> SettoreDAO
    GestoreController ..> EventoDAO
    GestoreController ..> FaseVenditaDAO
```

## Flusso: acquisto di un biglietto

```mermaid
sequenceDiagram
    actor C as Cliente
    participant G as ClienteMainFrame
    participant K as ClienteController
    participant D as BigliettoDAO
    participant P as PostgreSQL
    C->>G: seleziona evento, "Acquista Biglietto", sceglie settore
    G->>K: acquistaBiglietto(cliente, evento, settore)
    K->>K: controlla la fase attiva (prelazione solo abbonati)
    K->>D: insert(biglietto con prezzo base)
    D->>P: INSERT INTO Biglietti
    P->>P: trigger verifica_acquisto_biglietto
    alt regole rispettate
        P-->>G: ok, "Biglietto acquistato con successo!"
    else violazione
        P-->>G: eccezione, messaggio mostrato all'utente
    end
```

I controlli sono **doppi**: il controller dà risposte rapide, i trigger nel database garantiscono la coerenza anche se qualcuno scrive sul DB senza passare dall'app.

## Autenticazione
Le password sono salvate come hash **bcrypt** (libreria jBCrypt) e verificate con `BCrypt.checkpw`. La sessione è l'oggetto `AuthController` con l'utente corrente, passato di finestra in finestra.

## Build e dipendenze
Maven, Java 17. Dipendenze: driver PostgreSQL, jBCrypt; JUnit 5 per i test.

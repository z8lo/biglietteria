-- #############################################################################
-- #                                                                           #
-- #        FILE: 01_schema.sql (DDL - Data Definition Language)                  #
-- #                                                                           #
-- #############################################################################
-- Per pulizia, elimino le tabelle se esistono già (in ordine inverso di dipendenza)
DROP TABLE IF EXISTS Biglietti CASCADE;
DROP TABLE IF EXISTS Abbonamenti CASCADE;
DROP TABLE IF EXISTS FasiVendita CASCADE;
DROP TABLE IF EXISTS Eventi CASCADE;
DROP TABLE IF EXISTS Settori CASCADE;
DROP TABLE IF EXISTS Stadi CASCADE;
DROP TABLE IF EXISTS Utenti CASCADE;
DROP TYPE IF EXISTS TIPO_RUOLO;
DROP TYPE IF EXISTS TIPO_FASE;

-- Creazione di tipi, per migliorare la leggibilità e l'integrità dei dati
CREATE TYPE TIPO_RUOLO AS ENUM ('CLIENTE', 'GESTORE');
CREATE TYPE TIPO_FASE AS ENUM ('PRELAZIONE_ABBONATI', 'VENDITA_LIBERA');

-- Tabella per tutti gli utenti del sistema (generalizzazione)
CREATE TABLE Utenti (
    id_utente SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    codice_fiscale CHAR(16) UNIQUE NOT NULL,
    ruolo TIPO_RUOLO NOT NULL
);

-- Tabella degli stadi
CREATE TABLE Stadi (
    id_stadio SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    citta VARCHAR(100) NOT NULL,
    indirizzo VARCHAR(255)
);

-- Tabella dei settori di ogni stadio
CREATE TABLE Settori (
    id_settore SERIAL PRIMARY KEY,
    id_stadio INT NOT NULL REFERENCES Stadi(id_stadio) ON DELETE CASCADE,
    nome_settore VARCHAR(100) NOT NULL,
    capienza_massima INT NOT NULL CHECK (capienza_massima > 0),
    UNIQUE(id_stadio, nome_settore)
);

-- Tabella degli eventi calcistici
CREATE TABLE Eventi (
    id_evento SERIAL PRIMARY KEY,
    id_stadio INT NOT NULL REFERENCES Stadi(id_stadio) ON DELETE RESTRICT,
    nome_evento VARCHAR(255) NOT NULL,
    data_ora TIMESTAMP NOT NULL,
    stagione VARCHAR(10) NOT NULL,
    prezzo_biglietto_base DECIMAL(10, 2) NOT NULL CHECK (prezzo_biglietto_base >= 0)
);

-- Tabella per le fasi di vendita di un evento
CREATE TABLE FasiVendita (
    id_fase SERIAL PRIMARY KEY,
    id_evento INT NOT NULL REFERENCES Eventi(id_evento) ON DELETE CASCADE,
    tipo_fase TIPO_FASE NOT NULL,
    data_inizio TIMESTAMP NOT NULL,
    data_fine TIMESTAMP NOT NULL,
    CHECK (data_fine > data_inizio)
);

-- Tabella degli abbonamenti
CREATE TABLE Abbonamenti (
    id_abbonamento SERIAL PRIMARY KEY,
    id_cliente INT NOT NULL REFERENCES Utenti(id_utente) ON DELETE CASCADE,
    id_settore INT NOT NULL REFERENCES Settori(id_settore) ON DELETE RESTRICT,
    stagione VARCHAR(10) NOT NULL,
    UNIQUE(id_cliente, id_settore, stagione)
);

-- Tabella dei biglietti venduti
CREATE TABLE Biglietti (
    id_biglietto SERIAL PRIMARY KEY,
    id_evento INT NOT NULL REFERENCES Eventi(id_evento) ON DELETE CASCADE,
    id_settore INT NOT NULL REFERENCES Settori(id_settore) ON DELETE RESTRICT,
    id_acquirente INT NOT NULL REFERENCES Utenti(id_utente) ON DELETE RESTRICT,
    id_titolare INT NOT NULL REFERENCES Utenti(id_utente) ON DELETE RESTRICT,
    prezzo_finale DECIMAL(10, 2) NOT NULL,
    data_acquisto TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- #############################################################################
-- #                                                                           #
-- #        FILE: dati.sql (DML - Data Manipulation Language)                  #
-- #                                                                           #
-- #############################################################################

-- Inserimento Utenti (la password hash è stata rimpiazzata, di default questa corrisponde a 123456)
INSERT INTO Utenti (username, password_hash, nome, cognome, email, codice_fiscale, ruolo) VALUES
('admin_gestore', '$2a$10$UXIb3np.WxpXvWKVEdrMGeFcsQjmeCXZ.I9lzwvV9vYbyafSjS5Le', 'Mario', 'Rossi', 'mario.rossi@example.com', 'RSSMRA80A01H501A', 'GESTORE'),
('carlo_bianchi', '$2a$10$UXIb3np.WxpXvWKVEdrMGeFcsQjmeCXZ.I9lzwvV9vYbyafSjS5Le', 'Carlo', 'Bianchi', 'carlo.bianchi@example.com', 'BNCGRL85C12H501B', 'CLIENTE'),
('luca_verdi', '$2a$10$UXIb3np.WxpXvWKVEdrMGeFcsQjmeCXZ.I9lzwvV9vYbyafSjS5Le', 'Luca', 'Verdi', 'luca.verdi@example.com', 'VRDLCU88D23H501C', 'CLIENTE'),
('anna_esposito', '$2a$10$UXIb3np.WxpXvWKVEdrMGeFcsQjmeCXZ.I9lzwvV9vYbyafSjS5Le', 'Anna', 'Esposito', 'anna.esposito@example.com', 'SPNNNA90E45H501D', 'CLIENTE');

-- Inserimento Stadi e Settori
INSERT INTO Stadi (nome, citta, indirizzo) VALUES 
('Stadio Diego Armando Maradona', 'Napoli', 'Piazzale Vincenzo Tecchio');

INSERT INTO Settori (id_stadio, nome_settore, capienza_massima) VALUES 
(1, 'Curva B', 10000), 
(1, 'Distinti', 15000), 
(1, 'Tribuna Posillipo', 5000);

-- Inserimento Abbonamento per la stagione corrente
-- Carlo Bianchi (ID 2) si abbona alla Curva B (ID 1) per la stagione corrente
INSERT INTO Abbonamenti (id_cliente, id_settore, stagione) VALUES 
(2, 1, (EXTRACT(YEAR FROM now())::int || '/' || (EXTRACT(YEAR FROM now())::int + 1)));

-- Le date sono relative a NOW(), così la demo funziona sempre:
-- oggi è attiva la prelazione abbonati, tra 3 giorni parte la vendita libera.
-- Inserimento Evento
INSERT INTO Eventi (id_stadio, nome_evento, data_ora, stagione, prezzo_biglietto_base) VALUES 
(1, 'Napoli vs Juventus', now() + interval '10 days', (EXTRACT(YEAR FROM now())::int || '/' || (EXTRACT(YEAR FROM now())::int + 1)), 50.00);

-- Inserimento Fasi di Vendita per l'evento
INSERT INTO FasiVendita (id_evento, tipo_fase, data_inizio, data_fine) VALUES
(1, 'PRELAZIONE_ABBONATI', now() - interval '2 days', now() + interval '3 days'),
(1, 'VENDITA_LIBERA', now() + interval '3 days', now() + interval '9 days');

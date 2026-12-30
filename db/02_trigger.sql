-- #############################################################################
-- #                                                                           #
-- #        FILE: trigger.sql (Funzioni e Trigger)                             #
-- #                                                                           #
-- #############################################################################

-- Funzione di trigger per verificare che solo i 'CLIENTE' possano abbonarsi
CREATE OR REPLACE FUNCTION verifica_ruolo_cliente_abbonato()
RETURNS TRIGGER AS $$
DECLARE
    v_ruolo TIPO_RUOLO;
BEGIN
    -- Seleziono il ruolo dell'utente che si sta cercando di abbonare
    SELECT ruolo INTO v_ruolo FROM Utenti WHERE id_utente = NEW.id_cliente;

    -- Se il ruolo non è 'CLIENTE', blocco l'operazione sollevando un'eccezione
    IF v_ruolo != 'CLIENTE' THEN
        RAISE EXCEPTION 'Operazione non consentita: solo gli utenti con ruolo CLIENTE possono sottoscrivere abbonamenti.';
    END IF;

    -- Se il controllo passa, permetto l'inserimento/aggiornamento
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger che attiva la funzione prima di ogni inserimento o modifica su Abbonamenti
CREATE TRIGGER trg_before_insert_update_abbonamento
BEFORE INSERT OR UPDATE ON Abbonamenti
FOR EACH ROW
EXECUTE FUNCTION verifica_ruolo_cliente_abbonato();


-- Funzione per calcolare la capienza residua di un settore per un dato evento
CREATE OR REPLACE FUNCTION check_capienza_residua(p_id_evento INT, p_id_settore INT)
RETURNS INT AS $$
DECLARE
    v_capienza_max INT;
    v_abbonati_count INT;
    v_biglietti_venduti INT;
    v_stagione_evento VARCHAR;
BEGIN
    SELECT capienza_massima INTO v_capienza_max FROM Settori WHERE id_settore = p_id_settore;
    SELECT stagione INTO v_stagione_evento FROM Eventi WHERE id_evento = p_id_evento;
    SELECT COUNT(*) INTO v_abbonati_count FROM Abbonamenti WHERE id_settore = p_id_settore AND stagione = v_stagione_evento;
    SELECT COUNT(*) INTO v_biglietti_venduti FROM Biglietti WHERE id_evento = p_id_evento AND id_settore = p_id_settore;
    RETURN v_capienza_max - v_abbonati_count - v_biglietti_venduti;
END;
$$ LANGUAGE plpgsql;


-- Funzione di trigger per validare l'acquisto di un biglietto
CREATE OR REPLACE FUNCTION verifica_acquisto_biglietto()
RETURNS TRIGGER AS $$
DECLARE
    v_capienza_residua INT;
    v_fase_attiva RECORD;
    v_is_abbonato BOOLEAN;
    v_biglietti_extra_acquistati INT;
BEGIN
    v_capienza_residua := check_capienza_residua(NEW.id_evento, NEW.id_settore);
    IF v_capienza_residua <= 0 THEN
        RAISE EXCEPTION 'Capienza esaurita per il settore selezionato per questo evento.';
    END IF;

    SELECT * INTO v_fase_attiva FROM FasiVendita WHERE id_evento = NEW.id_evento AND NOW() BETWEEN data_inizio AND data_fine;
    IF v_fase_attiva IS NULL THEN
        RAISE EXCEPTION 'Nessuna fase di vendita è attualmente attiva per questo evento.';
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM Abbonamenti a
        JOIN Settori s ON a.id_settore = s.id_settore
        JOIN Eventi e ON s.id_stadio = e.id_stadio AND a.stagione = e.stagione
        WHERE a.id_cliente = NEW.id_acquirente AND e.id_evento = NEW.id_evento
    ) INTO v_is_abbonato;

    IF v_fase_attiva.tipo_fase = 'PRELAZIONE_ABBONATI' AND NOT v_is_abbonato THEN
        RAISE EXCEPTION 'Acquisto non consentito. Questa fase di vendita è riservata agli abbonati.';
    END IF;

    IF v_is_abbonato AND NEW.id_acquirente != NEW.id_titolare THEN
        SELECT COUNT(*) INTO v_biglietti_extra_acquistati
        FROM Biglietti
        WHERE id_evento = NEW.id_evento
          AND id_acquirente = NEW.id_acquirente
          AND id_acquirente != id_titolare;
        IF v_biglietti_extra_acquistati >= 1 THEN
            RAISE EXCEPTION 'Limite raggiunto. Un abbonato può acquistare al massimo un biglietto aggiuntivo per un''altra persona per questo evento.';
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger che attiva la funzione prima di ogni inserimento nella tabella Biglietti
CREATE TRIGGER trg_before_insert_biglietto
BEFORE INSERT ON Biglietti
FOR EACH ROW
EXECUTE FUNCTION verifica_acquisto_biglietto();

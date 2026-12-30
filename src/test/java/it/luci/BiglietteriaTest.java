package it.luci;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import it.luci.controller.AuthController;
import it.luci.controller.ClienteController;
import it.luci.db.DatabaseConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Test di integrazione: richiede il DB demo attivo (make up); altrimenti vengono saltati. */
class BiglietteriaTest {

    @BeforeAll
    static void dbDisponibile() {
        assumeTrue(DatabaseConnection.testConnection(), "DB non raggiungibile: avvia `make up`");
    }

    @Test
    void loginCorrettoESbagliato() {
        assertTrue(new AuthController().login("admin_gestore", "123456"));
        assertFalse(new AuthController().login("admin_gestore", "sbagliata"));
    }

    @Test
    void nonAbbonatoNonPuoComprareDuranteLaPrelazione() {
        // luca_verdi (id 3) non è abbonato: la fase attiva è riservata agli abbonati
        assertThrows(IllegalArgumentException.class, () -> new ClienteController().acquistaBiglietto(3, 1, 1));
    }
}

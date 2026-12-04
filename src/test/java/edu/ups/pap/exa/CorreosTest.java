package edu.ups.pap.exa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CorreosTest {
    private final Registro registro = new RegistroCorreo(solicitud -> true);

    private boolean valida(String correo) {
        return registro.registrar(new Solicitud("X", correo));
    }

    @Test void R01() throws Exception {
        for (var caso : App.cargarSolicitudes()) {
            assertEquals(caso.aceptada(), valida(caso.solicitud().correo()), caso.solicitud().codigo());
        }
    }

    @Test void R02() {
        for (String cuenta : new String[]{"n", "B4", "A0_m.q-7"}) {
            assertTrue(valida(cuenta + "@eSt.UpS.EdU.eC"));
            assertTrue(valida(cuenta + "@UpS.EdU.eC"));
        }
    }

    @Test void R03() {
        assertTrue(valida("a..b@ups.edu.ec"));
        for (String cuenta : new String[]{"_a", "b.", "a-", "x/y", "ñ", "a b", ""}) {
            assertFalse(valida(cuenta + "@ups.edu.ec"));
        }
    }

    @Test void R04() {
        assertTrue(valida("b@ups.edu.ec"));
        assertFalse(registro.registrar(null));
        assertFalse(valida(null));
        for (String correo : new String[]{"", " x@ups.edu.ec", "x@ups.edu.ec ",
                "x@ups.edu.ec\n", "x@sub.ups.edu.ec", "x@est.ups.edu.ec."}) {
            assertFalse(valida(correo));
        }
    }
}

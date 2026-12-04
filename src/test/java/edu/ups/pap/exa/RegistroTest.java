package edu.ups.pap.exa;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistroTest {
    @Test void E01() {
        Registro registro = new RegistroBase();
        assertTrue(registro.registrar(new Solicitud("B", null)));
        assertFalse(registro.registrar(new Solicitud(" \t", "a@ups.edu.ec")));
        assertFalse(registro.registrar(new Solicitud(null, "a@ups.edu.ec")));
        assertFalse(registro.registrar(null));
    }

    @Test void E02() {
        var llamadas = new ArrayList<Solicitud>();
        Registro registro = new RegistroCorreo(solicitud -> {
            llamadas.add(solicitud);
            return false;
        });
        var candidata = new Solicitud("C", "c1@ups.edu.ec");
        assertFalse(registro.registrar(new Solicitud("D", "c1@ejemplo.org")));
        assertFalse(registro.registrar(candidata));
        assertEquals(List.of(candidata), llamadas);
        assertSame(candidata, llamadas.getFirst());
    }

    @Test void E03() {
        var llamadas = new ArrayList<Solicitud>();
        var registro = new RegistroAuditoria(solicitud -> {
            llamadas.add(solicitud);
            return "K".equals(solicitud.codigo());
        });
        var aceptada = new Solicitud("K", null);
        var rechazada = new Solicitud("Z", null);
        assertTrue(registro.registrar(aceptada));
        assertFalse(registro.registrar(rechazada));
        assertEquals(List.of(aceptada, rechazada), llamadas);
        assertEquals(List.of(new Intento("K", true), new Intento("Z", false)), registro.historial());
    }

    @Test void E04() {
        var registro = new RegistroAuditoria(solicitud -> false);
        assertFalse(registro.registrar(null));
        var antes = registro.historial();
        assertEquals(List.of(new Intento(null, false)), antes);
        assertThrows(UnsupportedOperationException.class, () -> antes.add(new Intento("X", true)));
        assertFalse(registro.registrar(new Solicitud("X", null)));
        assertEquals(List.of(new Intento(null, false)), antes);
        assertEquals(List.of(new Intento(null, false), new Intento("X", false)), registro.historial());
    }
}

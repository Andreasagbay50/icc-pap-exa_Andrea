package edu.ups.pap.exa;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventosTest {
    private final Solicitud entrada = new Solicitud("Q", null);

    @Test void O01() {
        var eventos = new ArrayList<Solicitud>();
        var llamadas = new ArrayList<Solicitud>();
        var servicio = new ServicioRegistro(solicitud -> {
            llamadas.add(solicitud);
            return true;
        });
        servicio.suscribir(eventos::add);
        assertTrue(servicio.registrar(entrada));
        assertEquals(List.of(entrada), llamadas);
        assertEquals(List.of(entrada), eventos);
        assertSame(entrada, eventos.getFirst());
    }

    @Test void O02() {
        var eventos = new ArrayList<Solicitud>();
        var servicio = new ServicioRegistro(solicitud -> solicitud != entrada);
        servicio.suscribir(eventos::add);
        assertFalse(servicio.registrar(entrada));
        assertTrue(servicio.registrar(new Solicitud("P", null)));
        assertEquals(List.of(new Solicitud("P", null)), eventos);
    }

    @Test void O03() {
        var orden = new ArrayList<String>();
        var servicio = new ServicioRegistro(solicitud -> true);
        OyenteRegistro primero = solicitud -> orden.add("A");
        OyenteRegistro segundo = solicitud -> orden.add("B");
        servicio.suscribir(primero);
        servicio.suscribir(segundo);
        servicio.suscribir(primero);
        assertTrue(servicio.registrar(entrada));
        assertEquals(List.of("A", "B"), orden);
    }

    @Test void O04() {
        var eventos = new ArrayList<Solicitud>();
        var servicio = new ServicioRegistro(solicitud -> true);
        OyenteRegistro oyente = eventos::add;
        servicio.suscribir(oyente);
        servicio.desuscribir(oyente);
        assertTrue(servicio.registrar(entrada));
        assertTrue(eventos.isEmpty());
        servicio.suscribir(oyente);
        assertTrue(servicio.registrar(entrada));
        assertEquals(List.of(entrada), eventos);
    }
}

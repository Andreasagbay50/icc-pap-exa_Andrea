package edu.ups.pap.exa;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntegracionTest {
    @Test void I01() throws Exception {
        var auditoria = new RegistroAuditoria(new RegistroCorreo(new RegistroBase()));
        var servicio = new ServicioRegistro(auditoria);
        var eventos = new ArrayList<Solicitud>();
        servicio.suscribir(eventos::add);

        var casos = App.cargarSolicitudes();
        for (var caso : casos) {
            assertEquals(caso.aceptada(), servicio.registrar(caso.solicitud()), caso.solicitud().codigo());
        }

        assertEquals(casos.stream()
                .map(caso -> new Intento(caso.solicitud().codigo(), caso.aceptada()))
                .toList(), auditoria.historial());
        assertEquals(casos.stream().filter(App.Caso::aceptada).map(App.Caso::solicitud).toList(), eventos);
    }

    @Test void I02() {
        var auditoria = new RegistroAuditoria(new RegistroCorreo(new RegistroBase()));
        var servicio = new ServicioRegistro(auditoria);
        var recibidas = new ArrayList<Intento>();
        servicio.suscribir(solicitud -> recibidas.add(auditoria.historial().getLast()));

        assertFalse(servicio.registrar(new Solicitud("", "p@ups.edu.ec")));
        assertTrue(servicio.registrar(new Solicitud("v", "p@ups.edu.ec")));
        assertFalse(servicio.registrar(new Solicitud("m", "p@ups.edu.ec.xx")));

        assertEquals(List.of(new Intento("v", true)), recibidas);
        assertEquals(List.of(new Intento("", false), new Intento("v", true), new Intento("m", false)),
                auditoria.historial());
    }
}

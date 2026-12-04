package edu.ups.pap.exa;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionTest {
    @Test void C01() {
        var inicial = ConfiguracionRegistro.obtenerInstancia();
        assertNotNull(inicial);
        assertSame(inicial, ConfiguracionRegistro.obtenerInstancia());
    }

    @Test void C02() {
        var tipo = ConfiguracionRegistro.class;
        var acceso = assertDoesNotThrow(() -> tipo.getMethod("obtenerInstancia"));
        assertTrue(Modifier.isStatic(acceso.getModifiers()));
        assertNotNull(ConfiguracionRegistro.obtenerInstancia());
        assertTrue(Arrays.stream(tipo.getDeclaredConstructors())
                .allMatch(constructor -> Modifier.isPrivate(constructor.getModifiers())));
    }

    @Test void C03() {
        var configuracion = ConfiguracionRegistro.obtenerInstancia();
        assertEquals(Set.of("ups.edu.ec", "est.ups.edu.ec"), configuracion.dominiosPermitidos());
    }

    @Test void C04() {
        var configuracion = ConfiguracionRegistro.obtenerInstancia();
        var dominios = configuracion.dominiosPermitidos();
        assertTrue(dominios.contains("ups.edu.ec"));
        assertThrows(UnsupportedOperationException.class, () -> dominios.remove("ups.edu.ec"));
    }
}

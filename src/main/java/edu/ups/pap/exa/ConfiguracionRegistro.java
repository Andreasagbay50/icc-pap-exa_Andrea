package edu.ups.pap.exa;

import java.util.Set;

public final class ConfiguracionRegistro {
    private static ConfiguracionRegistro instacia;
    private static final Set<String> dominiosPermitidos = Set.of("ups.edu.ec", "est.ups.edu.ec");

    private ConfiguracionRegistro() {
    }

    public static ConfiguracionRegistro obtenerInstancia() {
        if (instacia == null) {
            instacia = new ConfiguracionRegistro();
        }
        return instacia;
    }

    public Set<String> dominiosPermitidos() {

        return dominiosPermitidos();
    }
}

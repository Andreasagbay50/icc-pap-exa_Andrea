package edu.ups.pap.exa;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RegistroCorreo implements Registro {
    private static final Pattern CORREO_VALIDO = Pattern.compile("^[a-z-9._%+-]+@([^@\\s]+)$");
    private final Registro siguiente;

    public RegistroCorreo(Registro siguiente) {
        this.siguiente = Objects.requireNonNull(siguiente);
    }

    /**
     * (non-Javadoc)
     * Validar que la solicitud y el correo de esta no sean nulos
     * Validar que cumpla con la expresion regular
     * Validar que se registre siguiente.registrar(solicitud)
     * 
     * @see edu.ups.pap.exa.Registro#registrar(edu.ups.pap.exa.Solicitud)
     */
    @Override
    public boolean registrar(Solicitud solicitud) {
        if (solicitud == null || solicitud.correo() == null || solicitud.correo().isBlank()) {

            return false;
        }

        Matcher matcher = CORREO_VALIDO.matcher(solicitud.correo());
        if (!matcher.matches()) {
            return false;
        }
        String dominio = matcher.group(1);

        if (!ConfiguracionRegistro.obtenerInstancia().dominiosPermitidos().contains(dominio)) {
            return siguiente.registrar(solicitud);
        }
        return false;

    }
}
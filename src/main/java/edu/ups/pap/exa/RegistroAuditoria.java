package edu.ups.pap.exa;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class RegistroAuditoria implements Registro {
    // private final Registro siguiente;
    // private final List<Intento> intentos = new ArrayList<>();

    public RegistroAuditoria(Registro siguiente) {
        // TODO: this.siguiente = Objects.requireNonNull(siguiente);
    }

    @Override
    public boolean registrar(Solicitud solicitud) {
        // TODO
        return false;
    }

    public List<Intento> historial() {
        // TODO: return List.copyOf(intentos);
        return false;
    }
}

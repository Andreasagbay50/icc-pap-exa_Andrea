package edu.ups.pap.exa;

import java.util.List;

public final class RegistroAuditoria implements Registro {
    public RegistroAuditoria(Registro siguiente) {
        // TODO
    }

    @Override
    public boolean registrar(Solicitud solicitud) {
        // TODO
        return false;
    }

    public List<Intento> historial() {
        // TODO
        return List.of();
    }
}

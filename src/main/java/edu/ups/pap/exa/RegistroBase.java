package edu.ups.pap.exa;

public final class RegistroBase implements Registro {
    private final Registro siguiente ; 
    protected  RegistroBase(){
        this.siguiente = null;
    }
    protected RegistroBase(Registro siguiente){
        this.siguiente = siguiente;
    }
    @Override
    public boolean registrar(Solicitud solicitud) {
        if(solicitud  == null || solicitud.codigo() == null || solicitud.codigo().isBlank()){
            return false;
        }
        return siguiente != null && siguiente.registrar(solicitud);
    }
}

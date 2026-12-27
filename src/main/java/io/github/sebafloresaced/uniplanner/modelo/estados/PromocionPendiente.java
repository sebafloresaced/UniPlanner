package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class PromocionPendiente implements EstadoMateria {

    // Consultas
    @Override
    public boolean tieneCursadaAprobada() {
        return true;
    }
    @Override
    public boolean tieneMateriaAprobada() {
        return false;
    }

    // Transiciones
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        return new Aprobada();
    }

}

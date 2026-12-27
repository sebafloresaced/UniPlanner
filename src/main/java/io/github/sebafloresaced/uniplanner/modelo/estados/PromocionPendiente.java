package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Cursada aprobada con promoción pendiente de confirmación. Permite satisfacer requisitos de
 * cursada, pero aún no acredita la materia.
 */
public class PromocionPendiente implements EstadoMateria {

    // Consultas
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tieneCursadaAprobada() {
        return true;
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tieneMateriaAprobada() {
        return false;
    }

    // Transiciones
    /**
     * {@inheritDoc}
     */
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        return new Aprobada();
    }

}

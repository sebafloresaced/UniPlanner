package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Cursada aprobada con examen final pendiente. Un aplazo conserva la regularidad.
 */
public class Regularizada implements  EstadoMateria {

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
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        return new Aprobada();
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean permiteRendirFinal() {
        return true;
    }

}

package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Cursada activa. Puede terminar por desaprobación, regularización o promoción.
 */
public class EnCurso implements EstadoMateria {

    // Consultas
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tieneCursadaAprobada() {
        return false;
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
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException {
        return new SinIniciar();
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public EstadoMateria regularizar() throws TransicionInvalidaException {
        return new Regularizada();
    }
    /**
     * {@inheritDoc}
     */
    @Override
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException {
        if (correlativasAprobadas) {
            return new Aprobada();
        }
        return new PromocionPendiente();
    }

}

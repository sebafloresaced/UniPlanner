package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Estado inicial o posterior a una cursada desaprobada. Permite iniciar la cursada.
 */
public class SinIniciar implements EstadoMateria {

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
    public EstadoMateria iniciarCursada() throws TransicionInvalidaException {
        return new EnCurso();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean permiteIniciarCursada() {
        return true;
    }

}

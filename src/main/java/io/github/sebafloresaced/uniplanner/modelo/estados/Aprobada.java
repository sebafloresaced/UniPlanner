package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Estado final de una materia aprobada por examen o promoción. Rechaza nuevas transiciones.
 */
public class Aprobada implements EstadoMateria {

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
        return true;
    }

}

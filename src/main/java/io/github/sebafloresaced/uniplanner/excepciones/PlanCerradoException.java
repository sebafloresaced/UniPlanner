package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando se intenta modificar un plan cerrado.
 */
public class PlanCerradoException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public PlanCerradoException(String message) {
        super(message);
    }
}

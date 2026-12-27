package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando faltan requisitos para cursar o rendir.
 */
public class CorrelativasInsuficientesException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public CorrelativasInsuficientesException(String message) {
        super(message);
    }
}

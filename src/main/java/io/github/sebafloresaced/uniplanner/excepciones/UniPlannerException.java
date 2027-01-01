package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Excepción base no comprobada para las reglas académicas de UniPlanner.
 */
public class UniPlannerException extends RuntimeException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public UniPlannerException(String message) {
        super(message);
    }

    public UniPlannerException(String message, Throwable cause) {
        super(message, cause);
    }
}

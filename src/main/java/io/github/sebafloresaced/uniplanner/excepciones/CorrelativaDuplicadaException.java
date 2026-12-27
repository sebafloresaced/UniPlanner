package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando se repite una correlativa directa.
 */
public class CorrelativaDuplicadaException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public CorrelativaDuplicadaException(String message) {
        super(message);
    }
}

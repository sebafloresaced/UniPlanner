package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando se intenta registrar otro ejemplar de un código existente.
 */
public class MateriaDuplicadaException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public MateriaDuplicadaException(String message) {
        super(message);
    }
}

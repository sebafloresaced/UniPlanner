package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando el estado actual impide la operación solicitada.
 */
public class TransicionInvalidaException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param mensaje descripción del error
     */
    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}

package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando el código solicitado no pertenece al plan.
 */
public class MateriaNoEncontradaException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param message descripción del error
     */
    public MateriaNoEncontradaException(String message) {
        super(message);
    }
}

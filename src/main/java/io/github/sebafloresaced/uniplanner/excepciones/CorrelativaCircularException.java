package io.github.sebafloresaced.uniplanner.excepciones;

/**
 * Se lanza cuando un requisito crea una dependencia circular directa o indirecta.
 */
public class CorrelativaCircularException extends UniPlannerException {
    /**
     * Crea la excepción con el detalle del problema.
     *
     * @param mensaje descripción del error
     */
    public CorrelativaCircularException(String mensaje) {
        super(mensaje);
    }
}

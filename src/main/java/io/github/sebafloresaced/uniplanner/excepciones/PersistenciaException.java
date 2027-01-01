package io.github.sebafloresaced.uniplanner.excepciones;

public class PersistenciaException extends UniPlannerException {
    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

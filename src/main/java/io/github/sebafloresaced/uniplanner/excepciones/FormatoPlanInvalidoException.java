package io.github.sebafloresaced.uniplanner.excepciones;

public class FormatoPlanInvalidoException extends PersistenciaException {
    public FormatoPlanInvalidoException(String message) {
        super(message);
    }

    public FormatoPlanInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

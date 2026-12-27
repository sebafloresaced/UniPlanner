package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Intento de examen final. La nota mínima para aprobar es 4.
 */
public class RegistroFinal extends RegistroEvaluacion {
    /** Umbral de aprobación del examen final. */
    private static final double NOTA_MINIMA_APROBACION = 4;

    /**
     * Registra la nota y la fecha original.
     *
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha del examen
     * @throws IllegalArgumentException si la nota no es finita o queda fuera del intervalo de 0 a 10
     * @throws NullPointerException si la fecha es nula
     */
    public RegistroFinal(double nota, LocalDate fecha) {
        super(nota, fecha);
    }

    /**
     * Indica si la nota es mayor o igual a 4.
     *
     * @return {@code true} si la nota es mayor o igual a 4
     */
    @Override
    public boolean estaAprobada() {
        return getNota() >= NOTA_MINIMA_APROBACION;
    }

    /**
     * Devuelve la fecha del examen si fue aprobado o un opcional vacío si hubo aplazo.
     *
     * @return la fecha del examen si fue aprobado o un opcional vacío si hubo aplazo
     */
    @Override
    public Optional<LocalDate> getFechaAprobacion() {
        if (estaAprobada())
            return Optional.of(getFecha());

        return Optional.empty();
    }
}

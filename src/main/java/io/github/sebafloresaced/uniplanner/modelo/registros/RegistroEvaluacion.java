package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Base común de las evaluaciones. Distingue la fecha original de la fecha efectiva de
 * aprobación.
 */
public abstract class RegistroEvaluacion {
    /** Calificación finita entre 0 y 10. */
    private final double nota;
    /** Fecha original, independiente de la confirmación. */
    private final LocalDate fecha;
    /**
     * Registra la nota y la fecha original.
     *
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha original de la evaluación
     * @throws IllegalArgumentException si la nota no es finita o queda fuera del intervalo de 0 a 10
     * @throws NullPointerException si la fecha es nula
     */
    protected RegistroEvaluacion(double nota, LocalDate fecha) {
        if (!Double.isFinite(nota) || nota < 0 || nota > 10)
            throw new IllegalArgumentException("La nota debe estar entre 0 y 10");
        this.nota = nota;
        this.fecha = Objects.requireNonNull(fecha, "La fecha no puede ser nula");
    }

    /**
     * Devuelve la calificación registrada.
     *
     * @return la calificación registrada
     */
    public double getNota() {
        return nota;
    }

    /**
     * Devuelve la fecha original de la evaluación.
     *
     * @return la fecha original de la evaluación
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Indica si la evaluación acredita la materia.
     *
     * @return {@code true} si la evaluación acredita la materia
     */
    public abstract boolean estaAprobada();

    /**
     * Devuelve la fecha del final aprobado o de confirmación de la promoción, o un opcional vacío si
     * la materia aún no está aprobada.
     *
     * @return la fecha del final aprobado o de confirmación de la promoción, o un opcional vacío si
     *         la materia aún no está aprobada
     */
    public abstract Optional<LocalDate> getFechaAprobacion();

}

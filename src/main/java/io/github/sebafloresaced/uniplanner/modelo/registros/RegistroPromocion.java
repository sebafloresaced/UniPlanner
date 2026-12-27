package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Promoción que nace pendiente y puede confirmarse una sola vez. La confirmación conserva la
 * fecha original.
 */
public class RegistroPromocion extends RegistroEvaluacion implements Cloneable {
    /** Fecha efectiva o {@code null} mientras la promoción esté pendiente. */
    private LocalDate fechaConfirmacion;

    /**
     * Registra la nota y la fecha original.
     *
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha original de la promoción
     * @throws IllegalArgumentException si la nota no es finita o queda fuera del intervalo de 0 a 10
     * @throws NullPointerException si la fecha es nula
     */
    public RegistroPromocion(double nota, LocalDate fecha) {
        super(nota, fecha);
        fechaConfirmacion = null;
    }

    /**
     * Indica si la promoción ya fue confirmada.
     *
     * @return {@code true} si la promoción ya fue confirmada
     */
    @Override
    public boolean estaAprobada() {
        return fechaConfirmacion != null;
    }

    /**
     * Fija la fecha efectiva de aprobación.
     *
     * @param fecha día de confirmación, igual o posterior al de la promoción
     * @throws NullPointerException si la fecha es nula
     * @throws IllegalStateException si ya se confirmó
     * @throws IllegalArgumentException si la confirmación es anterior a la promoción
     */
    public void confirmar(LocalDate fecha) {
        Objects.requireNonNull(fecha, "La fecha no puede ser nula");

        if (fechaConfirmacion != null)
            throw new IllegalStateException("La promoción ya fue confirmada");
        if (fecha.isBefore(getFecha()))
            throw new IllegalArgumentException("La confirmación no puede ser anterior a la promoción");

        fechaConfirmacion = fecha;
    }

    /**
     * Devuelve la fecha de confirmación o un opcional vacío mientras siga pendiente.
     *
     * @return la fecha de confirmación o un opcional vacío mientras siga pendiente
     */
    @Override
    public Optional<LocalDate> getFechaAprobacion() {
        return Optional.ofNullable(fechaConfirmacion);
    }

    /**
     * Copia la promoción con su nota y sus fechas actuales.
     *
     * @return un registro que puede confirmarse independientemente del original si aún está
     *         pendiente
     */
    @Override
    public RegistroPromocion clone() {
        try {
            return (RegistroPromocion) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

}

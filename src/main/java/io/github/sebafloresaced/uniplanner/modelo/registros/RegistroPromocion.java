package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class RegistroPromocion extends RegistroEvaluacion implements Cloneable {
    private LocalDate fechaConfirmacion;

    public RegistroPromocion(double nota, LocalDate fecha) {
        super(nota, fecha);
        fechaConfirmacion = null;
    }

    @Override
    public boolean estaAprobada() {
        return fechaConfirmacion != null;
    }

    public void confirmar(LocalDate fecha) {
        Objects.requireNonNull(fecha, "La fecha no puede ser nula");

        if (fechaConfirmacion != null)
            throw new IllegalStateException("La promoción ya fue confirmada");
        if (fecha.isBefore(getFecha()))
            throw new IllegalArgumentException("La confirmación no puede ser anterior a la promoción");

        fechaConfirmacion = fecha;
    }

    @Override
    public Optional<LocalDate> getFechaAprobacion() {
        return Optional.ofNullable(fechaConfirmacion);
    }

    @Override
    public RegistroPromocion clone() {
        try {
            return (RegistroPromocion) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

}

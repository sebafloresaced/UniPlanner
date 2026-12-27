package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public abstract class RegistroEvaluacion {
    private final double nota;
    private final LocalDate fecha;
    protected RegistroEvaluacion(double nota, LocalDate fecha) {
        if (!Double.isFinite(nota) || nota < 0 || nota > 10)
            throw new IllegalArgumentException("La nota debe estar entre 0 y 10");
        this.nota = nota;
        this.fecha = Objects.requireNonNull(fecha, "La fecha no puede ser nula");
    }

    public double getNota() {
        return nota;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public abstract boolean estaAprobada();

    public abstract Optional<LocalDate> getFechaAprobacion();

}

package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;

public abstract class RegistroEvaluacion {
    private final double nota;
    private final LocalDate fecha;

    public RegistroEvaluacion(double nota, LocalDate fecha) {
        this.nota = nota;
        this.fecha = fecha;
    }

    public double getNota() {
        return nota;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public abstract boolean estaAprobada();
}

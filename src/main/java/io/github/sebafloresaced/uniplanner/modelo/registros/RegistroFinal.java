package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;
import java.util.Optional;

public class RegistroFinal extends RegistroEvaluacion {
    private static final double NOTA_MINIMA_APROBACION = 4;

    public RegistroFinal(double nota, LocalDate fecha) {
        super(nota, fecha);
    }

    @Override
    public boolean estaAprobada() {
        return getNota() >= NOTA_MINIMA_APROBACION;
    }

    @Override
    public Optional<LocalDate> getFechaAprobacion() {
        if (estaAprobada())
            return Optional.of(getFecha());

        return Optional.empty();
    }
}

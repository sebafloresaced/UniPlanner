package io.github.sebafloresaced.uniplanner.modelo.registros;

import java.time.LocalDate;

public class RegistroPromocion extends RegistroEvaluacion {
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
        fechaConfirmacion = fecha;
    }

}

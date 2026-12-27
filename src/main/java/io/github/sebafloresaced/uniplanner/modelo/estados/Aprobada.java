package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class Aprobada implements EstadoMateria {

    // Consultas
    @Override
    public boolean tieneCursadaAprobada() {
        return true;
    }
    @Override
    public boolean tieneMateriaAprobada() {
        return true;
    }

}

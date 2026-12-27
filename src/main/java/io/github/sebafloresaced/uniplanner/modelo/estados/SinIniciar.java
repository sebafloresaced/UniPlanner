package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class SinIniciar implements EstadoMateria {

    // Consultas
    @Override
    public boolean tieneCursadaAprobada() {
        return false;
    }
    @Override
    public boolean tieneMateriaAprobada() {
        return false;
    }

    // Transiciones
    @Override
    public EstadoMateria iniciarCursada() throws TransicionInvalidaException {
        return new EnCurso();
    }

    @Override
    public boolean permiteIniciarCursada() {
        return true;
    }

}

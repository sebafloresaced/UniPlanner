package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class Regularizada implements  EstadoMateria {

    // Consultas
    @Override
    public boolean tieneCursadaAprobada() {
        return true;
    }
    @Override
    public boolean tieneMateriaAprobada() {
        return false;
    }

    // Transiciones
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        return new Aprobada();
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        return this;
    }

    @Override
    public boolean permiteRendirFinal() {
        return true;
    }

}

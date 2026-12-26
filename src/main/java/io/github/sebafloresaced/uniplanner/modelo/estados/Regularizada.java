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
    public EstadoMateria iniciarCursada() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria regularizar() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia tiene el final pendiente");
    }
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        return new Aprobada();
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        return this;
    }
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia tiene el final pendiente");
    }

    @Override
    public boolean permiteRendirFinal() {
        return true;
    }

}

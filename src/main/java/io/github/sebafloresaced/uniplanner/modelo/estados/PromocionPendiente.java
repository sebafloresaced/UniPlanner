package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class PromocionPendiente implements EstadoMateria {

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
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya se cursó");
    }
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        return new Aprobada();
    }

}

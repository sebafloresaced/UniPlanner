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
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }
    @Override
    public EstadoMateria regularizar() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }
    @Override
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia no se cursó");
    }

    @Override
    public boolean permiteIniciarCursada() {
        return true;
    }

}

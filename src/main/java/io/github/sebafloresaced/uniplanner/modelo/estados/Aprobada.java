package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.FormaAprobacion;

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

    // Transiciones
    @Override
    public EstadoMateria iniciarCursada() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria regularizar() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia ya está aprobada");
    }

}

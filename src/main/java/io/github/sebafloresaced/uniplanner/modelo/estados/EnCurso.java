package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public class EnCurso implements EstadoMateria {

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
        throw new TransicionInvalidaException("La materia ya está en curso");
    }
    @Override
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException {
        return new SinIniciar();
    }
    @Override
    public EstadoMateria regularizar() throws TransicionInvalidaException {
        return new Regularizada();
    }
    @Override
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException {
        if (correlativasAprobadas) {
            return new Aprobada();
        }
        return new PromocionPendiente();
    }
    @Override
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia está en curso");
    }
    @Override
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia está en curso");
    }
    @Override
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException {
        throw new TransicionInvalidaException("La materia está en curso");
    }

}

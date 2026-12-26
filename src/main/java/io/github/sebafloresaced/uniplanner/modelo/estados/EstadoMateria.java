package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

public interface EstadoMateria {

    // Consultas
    public boolean tieneCursadaAprobada();
    public boolean tieneMateriaAprobada();

    default boolean permiteIniciarCursada() {
        return false;
    }

    default boolean permiteRendirFinal() {
        return false;
    }

    // Transiciones
    public EstadoMateria iniciarCursada() throws TransicionInvalidaException;
    public EstadoMateria desaprobarCursada() throws TransicionInvalidaException;
    public EstadoMateria regularizar() throws TransicionInvalidaException;
    public EstadoMateria promocionar(boolean correlativasAprobadas) throws TransicionInvalidaException;
    public EstadoMateria aprobarFinal() throws TransicionInvalidaException;
    public EstadoMateria desaprobarFinal() throws TransicionInvalidaException;
    public EstadoMateria confirmarPromocion() throws TransicionInvalidaException;

}

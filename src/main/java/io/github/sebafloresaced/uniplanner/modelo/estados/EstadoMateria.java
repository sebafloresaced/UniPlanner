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
    default  EstadoMateria iniciarCursada() {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria desaprobarCursada() {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria regularizar() {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria promocionar(boolean correlativasAprobadas) {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria aprobarFinal() {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria desaprobarFinal() {
        throw new TransicionInvalidaException("");
    }

    default  EstadoMateria confirmarPromocion() {
        throw new TransicionInvalidaException("");
    }

}

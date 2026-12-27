package io.github.sebafloresaced.uniplanner.modelo.estados;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;

/**
 * Define las consultas y transiciones del patrón State. Cada transición válida devuelve el
 * estado que debe adoptar la situación académica. Por defecto, las transiciones se rechazan y
 * los permisos son falsos.
 */
public interface EstadoMateria {

    // Consultas
    /**
     * Indica si la cursada está aprobada, incluso cuando la promoción está pendiente.
     *
     * @return {@code true} si la cursada está aprobada, incluso cuando la promoción está pendiente
     */
    public boolean tieneCursadaAprobada();
    /**
     * Indica si la materia se aprobó por final o promoción confirmada.
     *
     * @return {@code true} si la materia se aprobó por final o promoción confirmada
     */
    public boolean tieneMateriaAprobada();

    /**
     * Indica si el estado permite iniciar la cursada sin evaluar correlativas.
     *
     * @return {@code true} si el estado permite iniciar la cursada sin evaluar correlativas
     */
    default boolean permiteIniciarCursada() {
        return false;
    }

    /**
     * Indica si el estado permite rendir final sin evaluar correlativas.
     *
     * @return {@code true} si el estado permite rendir final sin evaluar correlativas
     */
    default boolean permiteRendirFinal() {
        return false;
    }

    // Transiciones
    /**
     * Inicia un nuevo intento de cursada.
     *
     * @return {@link EnCurso}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link SinIniciar}
     */
    default  EstadoMateria iniciarCursada() {
        throw new TransicionInvalidaException("");
    }

    /**
     * Termina la cursada sin regularizar.
     *
     * @return {@link SinIniciar}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link EnCurso}
     */
    default  EstadoMateria desaprobarCursada() {
        throw new TransicionInvalidaException("");
    }

    /**
     * Deja la materia en condiciones de adeudar el final.
     *
     * @return {@link Regularizada}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link EnCurso}
     */
    default  EstadoMateria regularizar() {
        throw new TransicionInvalidaException("");
    }

    /**
     * Determina si se puede confirmar la promoción.
     *
     * @param correlativasAprobadas indica si todas las correlativas están aprobadas
     * @return {@link Aprobada} si se cumplen los requisitos o {@link PromocionPendiente} en caso
     *         contrario
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link EnCurso}
     */
    default  EstadoMateria promocionar(boolean correlativasAprobadas) {
        throw new TransicionInvalidaException("");
    }

    /**
     * Da por aprobada la materia mediante un examen final.
     *
     * @return {@link Aprobada}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link Regularizada}
     */
    default  EstadoMateria aprobarFinal() {
        throw new TransicionInvalidaException("");
    }

    /**
     * Conserva la regularidad tras un aplazo.
     *
     * @return el mismo estado {@link Regularizada}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link Regularizada}
     */
    default  EstadoMateria desaprobarFinal() {
        throw new TransicionInvalidaException("");
    }

    /**
     * Hace efectiva la promoción pendiente.
     *
     * @return {@link Aprobada}
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si el
     *         estado actual es distinto de {@link PromocionPendiente}
     */
    default  EstadoMateria confirmarPromocion() {
        throw new TransicionInvalidaException("");
    }

}

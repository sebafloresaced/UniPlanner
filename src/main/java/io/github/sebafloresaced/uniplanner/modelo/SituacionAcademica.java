package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.estados.EstadoMateria;
import io.github.sebafloresaced.uniplanner.modelo.estados.SinIniciar;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroEvaluacion;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroPromocion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Registra la cursada, los intentos de final y la promoción de una materia para un estudiante.
 * Comienza sin iniciar y sin evaluaciones.
 * <p>El estado determina las transiciones válidas. {@link HistorialAcademico} comprueba las
 * correlativas y calcula las fechas de confirmación.</p>
 */
public class SituacionAcademica implements  Cloneable {
    /** Estado que determina las transiciones válidas. */
    private EstadoMateria estado = new SinIniciar();
    /** Intentos de final en orden de carga. */
    private List<RegistroFinal> finales = new ArrayList<>();
    /** Promoción registrada o {@code null} si todavía no se obtuvo. */
    private RegistroPromocion promocion;

    // Transiciones
    /**
     * Inicia la cursada.
     *
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia ya se inició
     */
    public void iniciarCursada() throws TransicionInvalidaException {
        estado = estado.iniciarCursada();
    }

    /**
     * Devuelve la materia al estado sin iniciar para permitir otra cursada.
     *
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     */
    public void desaprobarCursada() throws TransicionInvalidaException {
        estado = estado.desaprobarCursada();
    }

    /**
     * Aprueba la cursada y deja pendiente el examen final.
     *
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     */
    public void regularizar() throws TransicionInvalidaException {
        estado = estado.regularizar();
    }

    /**
     * Registra una promoción y la confirma si se conoce la fecha efectiva.
     *
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha original de la promoción
     * @param fechaConfirmacion fecha efectiva o un opcional vacío si faltan correlativas
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     * @throws IllegalArgumentException si la nota es inválida o la confirmación precede a la
     *         promoción
     * @throws NullPointerException si la fecha o el contenedor de confirmación son nulos
     */
    public void promocionar(double nota, LocalDate fecha, Optional<LocalDate> fechaConfirmacion) {
        RegistroPromocion registro = new RegistroPromocion(nota, fecha);
        EstadoMateria nuevoEstado = estado.promocionar(fechaConfirmacion.isPresent());
        if (fechaConfirmacion.isPresent())
            registro.confirmar(fechaConfirmacion.get());
        promocion = registro;
        estado = nuevoEstado;
    }

    /**
     * Agrega un intento. Los aplazos mantienen la regularidad y pueden cargarse fuera de orden. Una
     * nota de 4 o más cierra la materia.
     *
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha del examen
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está regularizada
     * @throws IllegalArgumentException si la nota es inválida o la aprobación es anterior a un
     *         intento registrado
     * @throws NullPointerException si la fecha es nula
     */
    public void registrarFinal(double nota, LocalDate fecha) {
        RegistroFinal registro = new RegistroFinal(nota, fecha);
        EstadoMateria nuevoEstado;
        if (registro.estaAprobada()) {
            nuevoEstado = estado.aprobarFinal();
            validarFechaAprobacion(fecha);
        } else {
            nuevoEstado = estado.desaprobarFinal();
        }
        finales.add(registro);
        estado = nuevoEstado;
    }

    /**
     * Aprueba una promoción pendiente sin cambiar la fecha original.
     *
     * @param fecha fecha efectiva calculada por el historial
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si no hay
     *         una promoción pendiente
     * @throws IllegalArgumentException si la confirmación es anterior a la promoción
     * @throws NullPointerException si la fecha es nula
     */
    public void confirmarPromocion(LocalDate fecha) throws TransicionInvalidaException {
        EstadoMateria nuevoEstado = estado.confirmarPromocion();
        promocion.confirmar(fecha);
        this.estado = nuevoEstado;
    }

    // Consultas académicas
    /**
     * Indica si la cursada está aprobada, incluso cuando la promoción está pendiente.
     *
     * @return {@code true} si la cursada está aprobada, incluso cuando la promoción está pendiente
     */
    public boolean tieneCursadaAprobada() {
        return estado.tieneCursadaAprobada();
    }

    /**
     * Indica si la materia se aprobó por final o promoción confirmada.
     *
     * @return {@code true} si la materia se aprobó por final o promoción confirmada
     */
    public boolean tieneMateriaAprobada() {
        return estado.tieneMateriaAprobada();
    }

    /**
     * Indica si la promoción todavía espera confirmación.
     *
     * @return {@code true} si la promoción todavía espera confirmación
     */
    public boolean tienePromocionPendiente() {
        return promocion != null && !promocion.estaAprobada();
    }

    /**
     * Indica si la aprobación se obtuvo por promoción confirmada.
     *
     * @return {@code true} si la aprobación se obtuvo por promoción confirmada
     */
    public boolean estaPromocionada() {
        return promocion != null && promocion.estaAprobada();
    }

    /**
     * Indica si el estado permite iniciar la cursada sin evaluar correlativas.
     *
     * @return {@code true} si el estado permite iniciar la cursada sin evaluar correlativas
     */
    public boolean permiteIniciarCursada() {
        return estado.permiteIniciarCursada();
    }

    /**
     * Indica si el estado permite rendir final sin evaluar correlativas.
     *
     * @return {@code true} si el estado permite rendir final sin evaluar correlativas
     */
    public boolean permiteRendirFinal() {
        return estado.permiteRendirFinal();
    }

    // Consultas Estadísticas
    /**
     * Devuelve el número de intentos de final, incluidos los aplazos.
     *
     * @return el número de intentos de final, incluidos los aplazos
     */
    public int getCantidadFinalesRendidos() {
        return finales.size();
    }

    /**
     * Devuelve la cantidad de finales con nota inferior a 4.
     *
     * @return la cantidad de finales con nota inferior a 4
     */
    public int getCantidadAplazos() {
        int cantidad = 0;
        for (RegistroFinal registro : finales) {
            if (!registro.estaAprobada())
                cantidad++;
        }
        return cantidad;
    }

    /**
     * Devuelve una copia inmodificable de los finales en orden de carga.
     *
     * @return una copia inmodificable de los finales en orden de carga
     */
    public List<RegistroFinal> getFinales() {
        return List.copyOf(finales);
    }

    /**
     * Devuelve la promoción confirmada o el final aprobado, o un opcional vacío si la materia sigue
     * pendiente.
     *
     * @return la promoción confirmada o el final aprobado, o un opcional vacío si la materia sigue
     *         pendiente
     */
    public Optional<RegistroEvaluacion> getEvaluacionAprobada() {
        if (estaPromocionada())
            return Optional.of(promocion);
        if (!finales.isEmpty() && finales.getLast().estaAprobada())
            return Optional.of(finales.getLast());
        return Optional.empty();
    }

    // Implementación con flatMap
    /**
     * Devuelve la fecha del final aprobado o de confirmación de la promoción, o un opcional vacío si
     * la materia aún no está aprobada.
     *
     * @return la fecha del final aprobado o de confirmación de la promoción, o un opcional vacío si
     *         la materia aún no está aprobada
     */
    public Optional<LocalDate> getFechaAprobacion() {
        return getEvaluacionAprobada().flatMap(RegistroEvaluacion::getFechaAprobacion);
    }

    /* Implementación sin flatMap
    public Optional<LocalDate> getFechaAprobacion() {
        Optional<RegistroEvaluacion> evaluacion = getEvaluacionAprobada();
        if (evaluacion.isPresent())
            return evaluacion.get().getFechaAprobacion();
        return Optional.empty();
    }
     */

    /**
     * Devuelve la fecha original de promoción, incluso si está pendiente, o un opcional vacío si no
     * hubo promoción.
     *
     * @return la fecha original de promoción, incluso si está pendiente, o un opcional vacío si no
     *         hubo promoción
     */
    public Optional<LocalDate> getFechaPromocion() {
        if (promocion == null)
            return Optional.empty();
        return Optional.of(promocion.getFecha());
    }

    /**
     * Verifica la cronología de un final aprobado.
     *
     * @param fecha día de la aprobación propuesta
     * @throws IllegalArgumentException si algún intento registrado es posterior
     */
    private void validarFechaAprobacion(LocalDate fecha) {
        for (RegistroFinal registro : finales) {
            if (registro.getFecha().isAfter(fecha))
                throw new IllegalArgumentException("La aprobación no puede ser anterior a un final rendido");
        }
    }

    /**
     * Copia el progreso y conserva las referencias al estado sin datos mutables y a los finales
     * inmutables.
     *
     * @return una situación con su propia lista de finales y una copia de la promoción si existe
     */
    @Override
    public SituacionAcademica clone() {
        try {
            SituacionAcademica clon = (SituacionAcademica) super.clone();
            clon.finales = new ArrayList<>(finales);
            if (promocion != null)
                clon.promocion = promocion.clone();
            return clon;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

}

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

public class SituacionAcademica implements  Cloneable {
    private EstadoMateria estado = new SinIniciar();
    private List<RegistroFinal> finales = new ArrayList<>();
    private RegistroPromocion promocion;

    // Transiciones
    public void iniciarCursada() throws TransicionInvalidaException {
        estado = estado.iniciarCursada();
    }

    public void desaprobarCursada() throws TransicionInvalidaException {
        estado = estado.desaprobarCursada();
    }

    public void regularizar() throws TransicionInvalidaException {
        estado = estado.regularizar();
    }

    public void promocionar(double nota, LocalDate fecha, Optional<LocalDate> fechaConfirmacion) {
        RegistroPromocion registro = new RegistroPromocion(nota, fecha);
        EstadoMateria nuevoEstado = estado.promocionar(fechaConfirmacion.isPresent());
        if (fechaConfirmacion.isPresent())
            registro.confirmar(fechaConfirmacion.get());
        promocion = registro;
        estado = nuevoEstado;
    }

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

    public void confirmarPromocion(LocalDate fecha) throws TransicionInvalidaException {
        EstadoMateria nuevoEstado = estado.confirmarPromocion();
        promocion.confirmar(fecha);
        this.estado = nuevoEstado;
    }

    // Consultas académicas
    public boolean tieneCursadaAprobada() {
        return estado.tieneCursadaAprobada();
    }

    public boolean tieneMateriaAprobada() {
        return estado.tieneMateriaAprobada();
    }

    public boolean tienePromocionPendiente() {
        return promocion != null && !promocion.estaAprobada();
    }

    public boolean estaPromocionada() {
        return promocion != null && promocion.estaAprobada();
    }

    public boolean permiteIniciarCursada() {
        return estado.permiteIniciarCursada();
    }

    public boolean permiteRendirFinal() {
        return estado.permiteRendirFinal();
    }

    // Consultas Estadísticas
    public int getCantidadFinalesRendidos() {
        return finales.size();
    }

    public int getCantidadAplazos() {
        int cantidad = 0;
        for (RegistroFinal registro : finales) {
            if (!registro.estaAprobada())
                cantidad++;
        }
        return cantidad;
    }

    public List<RegistroFinal> getFinales() {
        return List.copyOf(finales);
    }

    public Optional<RegistroEvaluacion> getEvaluacionAprobada() {
        if (estaPromocionada())
            return Optional.of(promocion);
        if (!finales.isEmpty() && finales.getLast().estaAprobada())
            return Optional.of(finales.getLast());
        return Optional.empty();
    }

    // Implementación con flatMap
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

    public Optional<LocalDate> getFechaPromocion() {
        if (promocion == null)
            return Optional.empty();
        return Optional.of(promocion.getFecha());
    }

    private void validarFechaAprobacion(LocalDate fecha) {
        for (RegistroFinal registro : finales) {
            if (registro.getFecha().isAfter(fecha))
                throw new IllegalArgumentException("La aprobación no puede ser anterior a un final rendido");
        }
    }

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

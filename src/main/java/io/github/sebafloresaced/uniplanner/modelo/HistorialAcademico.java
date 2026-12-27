package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException;
import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroEvaluacion;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.DoubleStream;

public class HistorialAcademico implements Cloneable {
    private final PlanEstudios planEstudios;
    private Map<Materia, SituacionAcademica> situaciones = new HashMap<>();

    public HistorialAcademico(PlanEstudios planEstudios) {
        this.planEstudios = Objects.requireNonNull(planEstudios);
        if (!planEstudios.estaCerrado())
            throw new IllegalStateException("El plan de estudios debe estar cerrado");
        for (Materia materia : planEstudios.getMaterias()) {
            situaciones.put(materia, new SituacionAcademica());
        }
    }

    // Getters
    public PlanEstudios getPlanEstudios() {
        return planEstudios;
    }

    // Validación de correlatividades
    private boolean tieneCorrelativasRegularizadas(Materia materia) {
        return materia.getCorrelativas().stream()
                .allMatch(c -> situaciones.get(c).tieneCursadaAprobada());
    }

    private boolean tieneCorrelativasAprobadas(Materia materia) {
        return materia.getCorrelativas().stream()
                .allMatch(c -> situaciones.get(c).tieneMateriaAprobada());
    }

    public boolean puedeCursar(String codigo) {
        Materia materia = planEstudios.buscarMateria(codigo);
        return situaciones.get(materia).permiteIniciarCursada() && tieneCorrelativasRegularizadas(materia);
    }

    public boolean puedeRendirFinal(String codigo) {
        Materia materia = planEstudios.buscarMateria(codigo);
        return situaciones.get(materia).permiteRendirFinal() && tieneCorrelativasAprobadas(materia);
    }

    // Operaciones académicas
    public void iniciarCursada(String codigo) throws CorrelativasInsuficientesException, TransicionInvalidaException {
        Materia materia = planEstudios.buscarMateria(codigo);
        if (!tieneCorrelativasRegularizadas(materia))
            throw new CorrelativasInsuficientesException("No cumple las correlativas necesarias para cursar");
        situaciones.get(materia).iniciarCursada();
    }

    public void desaprobarCursada(String codigo) throws TransicionInvalidaException {
        obtenerSituacion(codigo).desaprobarCursada();
    }

    public void regularizar(String codigo) throws TransicionInvalidaException {
        obtenerSituacion(codigo).regularizar();
    }

    private void promocionarInterno(String codigo, double nota, LocalDate fecha) {
        Materia materia = planEstudios.buscarMateria(codigo);
        SituacionAcademica situacion = situaciones.get(materia);
        Optional<LocalDate> fechaConfirmacion = Optional.empty();
        if (tieneCorrelativasAprobadas(materia)) {
            fechaConfirmacion = Optional.of(calcularFechaConfirmacion(materia, fecha));
        }
        situacion.promocionar(nota, fecha, fechaConfirmacion);
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia);
    }

    public void promocionar(String codigo, double nota, LocalDate fecha) {
        ejecutarAtomicamente(copia -> copia.promocionarInterno(codigo, nota, fecha));
    }

    private void registrarFinalInterno(String codigo, double nota, LocalDate fecha) {
        Materia materia = planEstudios.buscarMateria(codigo);
        LocalDate ultimaFecha = getUltimaFechaAprobacionCorrelativas(materia).orElse(fecha);
        if (fecha.isBefore(ultimaFecha))
            throw new IllegalArgumentException("El final no puede ser anterior a la aprobación de sus correlativas");
        SituacionAcademica situacion = situaciones.get(materia);
        situacion.registrarFinal(nota, fecha);
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia);
    }

    public void registrarFinal(String codigo, double nota, LocalDate fecha) {
        ejecutarAtomicamente(copia -> copia.registrarFinalInterno(codigo, nota, fecha));
    }

    private void confirmarPromocionesPendientes(Materia aprobada) {
        for (Materia materia : situaciones.keySet()) {
            SituacionAcademica situacion = situaciones.get(materia);
            if (situacion.tienePromocionPendiente()
                    && materia.getCorrelativas().contains(aprobada)
                    && tieneCorrelativasAprobadas(materia)) {
                LocalDate fechaPromocion = situacion.getFechaPromocion().orElseThrow();
                LocalDate fechaConfirmacion = calcularFechaConfirmacion(materia, fechaPromocion);
                situacion.confirmarPromocion(fechaConfirmacion);
                confirmarPromocionesPendientes(materia);
            }
        }
    }

    private Optional<LocalDate> getUltimaFechaAprobacionCorrelativas(Materia materia) {
        LocalDate ultimaFecha = null;
        for (Materia correlativa : materia.getCorrelativas()) {
            SituacionAcademica situacion = situaciones.get(correlativa);
            LocalDate fecha = situacion.getFechaAprobacion()
                    .orElseThrow(() -> new CorrelativasInsuficientesException("La correlativa no está aprobada"));
            if (ultimaFecha == null || fecha.isAfter(ultimaFecha))
                ultimaFecha = fecha;
        }
        return Optional.ofNullable(ultimaFecha);
    }

    private LocalDate calcularFechaConfirmacion(Materia materia, LocalDate fechaPromocion) {
        LocalDate ultimaFecha = getUltimaFechaAprobacionCorrelativas(materia).orElse(fechaPromocion);
        if (ultimaFecha.isAfter(fechaPromocion))
            return ultimaFecha;
        return fechaPromocion;
    }

    public Optional<LocalDate> getFechaAprobacion(String codigo) {
        return obtenerSituacion(codigo).getFechaAprobacion();
    }

    // Consultas
    public List<Materia> getMateriasHabilitadas() {
        return situaciones.keySet().stream()
                .filter(materia -> puedeCursar(materia.getCodigo()))
                .toList();
    }

    public List<Materia> getMateriasAprobadas() {
        return situaciones.entrySet().stream()
                .filter(entrada -> entrada.getValue().tieneMateriaAprobada())
                .map(Map.Entry::getKey)
                .toList();
    }

    public List<Materia> getFinalesHabilitados() {
        return situaciones.keySet().stream()
                .filter(materia -> puedeRendirFinal(materia.getCodigo()))
                .toList();
    }

    public List<Materia> getPromocionesPendientes() {
        return situaciones.keySet().stream()
                .filter(materia -> situaciones.get(materia).tienePromocionPendiente())
                .toList();
    }

    public List<RegistroFinal> getFinalesRendidos() {
        return situaciones.values().stream()
                .flatMap(situacion -> situacion.getFinales().stream())
                .sorted(Comparator.comparing(RegistroFinal::getFecha))
                .toList();
    }

    // Estadísticas
    public int getCantidadMateriasAprobadas() {
        return (int) situaciones.values().stream()
                .filter(SituacionAcademica::tieneMateriaAprobada)
                .count();
    }

    public int getCantidadFinalesPendientes() {
        return (int) situaciones.values().stream()
                .filter(SituacionAcademica::permiteRendirFinal)
                .count();
    }

    public double getPorcentajeAvance() {
        return 100.0 * getCantidadMateriasAprobadas() / situaciones.size();
    }

    private double calcularPromedio(boolean incluirAplazos) {
        DoubleStream aprobadas = situaciones.values().stream()
                .map(SituacionAcademica::getEvaluacionAprobada)
                .flatMap(Optional::stream)
                .mapToDouble(RegistroEvaluacion::getNota);

        if (!incluirAplazos)
            return aprobadas.average().orElse(0.0);

        DoubleStream aplazos = situaciones.values().stream()
                .flatMap(situacion -> situacion.getFinales().stream())
                .filter(registro -> !registro.estaAprobada())
                .mapToDouble(RegistroFinal::getNota);

        return DoubleStream.concat(aprobadas, aplazos)
                .average()
                .orElse(0.0);
    }

    public double getPromedioConAplazos() {
        return calcularPromedio(true);
    }

    public double getPromedioSinAplazos() {
        return calcularPromedio(false);
    }

    public int getCantidadTotalAplazos() {
        return situaciones.values().stream()
                .mapToInt(SituacionAcademica::getCantidadAplazos)
                .sum();
    }

    // Auxiliar
    private SituacionAcademica obtenerSituacion(String codigo) {
        return situaciones.get(planEstudios.buscarMateria(codigo));
    }

    @Override
    public HistorialAcademico clone() {
        try {
            HistorialAcademico clon = (HistorialAcademico) super.clone();
            clon.situaciones = new HashMap<>();
            for (Map.Entry<Materia, SituacionAcademica> entrada : situaciones.entrySet()) {
                clon.situaciones.put(entrada.getKey(), entrada.getValue().clone());
            }
            return clon;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    private void ejecutarAtomicamente(Consumer<HistorialAcademico> operacion) {
        HistorialAcademico copia = this.clone();
        operacion.accept(copia);
        this.situaciones = copia.situaciones;
    }

}

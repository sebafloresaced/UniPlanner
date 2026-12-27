package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException;
import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroEvaluacion;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;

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
        for (Materia correlativa : materia.getCorrelativas()) {
            if (!situaciones.get(correlativa).tieneCursadaAprobada())
                return false;
        }
        return true;
    }

    private boolean tieneCorrelativasAprobadas(Materia materia) {
        for (Materia correlativa : materia.getCorrelativas()) {
            if (!situaciones.get(correlativa).tieneMateriaAprobada())
                return false;
        }
        return true;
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
        List<Materia> habilitadas = new ArrayList<>();
        for (Materia materia : situaciones.keySet()) {
            if (puedeCursar(materia.getCodigo()))
                habilitadas.add(materia);
        }
        return habilitadas;
    }

    public List<Materia> getFinalesHabilitados() {
        List<Materia> habilitadas = new ArrayList<>();
        for (Materia materia : situaciones.keySet()) {
            if (puedeRendirFinal(materia.getCodigo()))
                habilitadas.add(materia);
        }
        return habilitadas;
    }

    public List<Materia> getPromocionesPendientes() {
        List<Materia> pendientes = new ArrayList<>();
        for (Materia materia : situaciones.keySet()) {
            if (situaciones.get(materia).tienePromocionPendiente())
                pendientes.add(materia);
        }
        return pendientes;
    }

    // Estadísticas
    public int getCantidadMateriasAprobadas() {
        int cantidad = 0;
        for (SituacionAcademica situacion : situaciones.values()) {
            if (situacion.tieneMateriaAprobada())
                cantidad++;
        }
        return cantidad;
    }

    public int getCantidadFinalesPendientes() {
        int cantidad = 0;
        for (SituacionAcademica situacion : situaciones.values()) {
            if (situacion.permiteRendirFinal())
                cantidad++;
        }
        return cantidad;
    }

    public double getPorcentajeAvance() {
        return 100.0 * getCantidadMateriasAprobadas() / situaciones.size();
    }

    private double calcularPromedio(boolean incluirAplazos) {
        double suma = 0;
        int cantidad = 0;
        for (SituacionAcademica situacion : situaciones.values()) {
            Optional<RegistroEvaluacion> aprobacion = situacion.getEvaluacionAprobada();

            if (aprobacion.isPresent()) {
                suma += aprobacion.get().getNota();
                cantidad++;
            }

            if (incluirAplazos) {
                for (RegistroFinal registro : situacion.getFinales()) {
                    if (!registro.estaAprobada()) {
                        suma += registro.getNota();
                        cantidad++;
                    }
                }
            }
        }
        return cantidad == 0 ? 0.0 : suma / cantidad;
    }

    public double getPromedioConAplazos() {
        return calcularPromedio(true);
    }

    public double getPromedioSinAplazos() {
        return calcularPromedio(false);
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

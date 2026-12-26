package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException;
import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroEvaluacion;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;

import java.time.LocalDate;
import java.util.*;

public class HistorialAcademico {
    private final PlanEstudios planEstudios;
    private final Map<Materia, SituacionAcademica> situaciones = new HashMap<>();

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

    public void promocionar(String codigo, double nota, LocalDate fecha) throws TransicionInvalidaException {
        Materia materia = planEstudios.buscarMateria(codigo);
        SituacionAcademica situacion = situaciones.get(materia);
        situacion.promocionar(nota, fecha, tieneCorrelativasAprobadas(materia));
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia, fecha);
    }

    public void registrarFinal(String codigo, double nota, LocalDate fecha)
            throws CorrelativasInsuficientesException, TransicionInvalidaException {

        Materia materia = planEstudios.buscarMateria(codigo);
        if (!tieneCorrelativasAprobadas(materia))
            throw new CorrelativasInsuficientesException("No cumple las correlativas necesarias para rendir");
        SituacionAcademica situacion = situaciones.get(materia);
        situacion.registrarFinal(nota, fecha);
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia, fecha);
    }

    private void confirmarPromocionesPendientes(Materia aprobada, LocalDate fecha) throws TransicionInvalidaException {
        for (Materia materia : situaciones.keySet()) {
            SituacionAcademica situacion = situaciones.get(materia);

            if (situacion.tienePromocionPendiente()
                    && materia.getCorrelativas().contains(aprobada)
                    && tieneCorrelativasAprobadas(materia)) {
                situacion.confirmarPromocion(fecha);
                confirmarPromocionesPendientes(materia, fecha);
            }
        }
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
        if (situaciones.isEmpty())
            return 0.0;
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

}

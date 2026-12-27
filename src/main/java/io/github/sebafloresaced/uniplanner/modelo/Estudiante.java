package io.github.sebafloresaced.uniplanner.modelo;

import java.time.LocalDate;
import java.util.List;

public class Estudiante {
    private final String nombre;
    private final String apellido;
    private final String legajo;
    private final HistorialAcademico historialAcademico;

    public Estudiante(String nombre, String apellido, String legajo, PlanEstudios planEstudios) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        if (apellido == null || apellido.isBlank())
            throw new IllegalArgumentException("El apellido no puede estar vacío");
        if (legajo == null || legajo.isBlank())
            throw new IllegalArgumentException("El legajo no puede estar vacío");

        this.nombre = nombre;
        this.apellido = apellido;
        this.legajo = legajo;
        this.historialAcademico = new HistorialAcademico(planEstudios);
    }

    // Delegación
    public void iniciarCursada(String codigo) {
        historialAcademico.iniciarCursada(codigo);
    }

    public void regularizar(String codigo) {
        historialAcademico.regularizar(codigo);
    }

    public void registrarFinal(String codigo, double nota, LocalDate fecha) {
        historialAcademico.registrarFinal(codigo, nota, fecha);
    }

    public void desaprobarCursada(String codigo) {
        historialAcademico.desaprobarCursada(codigo);
    }

    public void promocionar(String codigo, double nota, LocalDate fecha) {
        historialAcademico.promocionar(codigo, nota, fecha);
    }

    public double getPromedioConAplazos() {
        return historialAcademico.getPromedioConAplazos();
    }

    public double getPromedioSinAplazos() {
        return historialAcademico.getPromedioSinAplazos();
    }

    public int getCantidadFinalesPendientes() {
        return historialAcademico.getCantidadFinalesPendientes();
    }

    public List<Materia> getMateriasHabilitadas() {
        return historialAcademico.getMateriasHabilitadas();
    }

    public List<Materia> getFinalesHabilitados() {
        return historialAcademico.getFinalesHabilitados();
    }

    public List<Materia> getPromocionesPendientes() {
        return historialAcademico.getPromocionesPendientes();
    }

    public double getPorcentajeAvance() {
        return historialAcademico.getPorcentajeAvance();
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getLegajo() {
        return legajo;
    }

    public String getNombreCompleto() {
        return getNombre() + " " + getApellido();
    }

    public PlanEstudios getPlanEstudios() {
        return historialAcademico.getPlanEstudios();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Estudiante)) return false;
        Estudiante estudiante = (Estudiante) o;
        return legajo.equals(estudiante.legajo);
    }

    @Override
    public int hashCode() {
        return legajo.hashCode();
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " - Legajo: " + legajo;
    }

    public int getCantidadMateriasAprobadas() {
        return historialAcademico.getCantidadMateriasAprobadas();
    }

    public boolean puedeCursar(String codigo) {
        return historialAcademico.puedeCursar(codigo);
    }

    public boolean puedeRendirFinal(String codigo) {
        return historialAcademico.puedeRendirFinal(codigo);
    }
}

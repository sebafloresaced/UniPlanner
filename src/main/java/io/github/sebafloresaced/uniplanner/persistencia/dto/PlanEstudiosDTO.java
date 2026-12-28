package io.github.sebafloresaced.uniplanner.persistencia.dto;

import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;

import java.util.ArrayList;
import java.util.List;

public class PlanEstudiosDTO {
    private String nombre;
    private List<MateriaDTO> materias = new ArrayList<>();
    private boolean cerrado;

    public PlanEstudiosDTO() { }

    public PlanEstudiosDTO(String nombre, List<MateriaDTO> materias, boolean cerrado) {
        this.nombre = nombre;
        this.materias = new ArrayList<>(materias);
        this.cerrado = cerrado;
    }

    public boolean isCerrado() {
        return cerrado;
    }

    public void setCerrado(boolean cerrado) {
        this.cerrado = cerrado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<MateriaDTO> getMaterias() {
        return materias;
    }

    public void setMaterias(List<MateriaDTO> materias) {
        this.materias = new ArrayList<>(materias);
    }

}
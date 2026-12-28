package io.github.sebafloresaced.uniplanner.persistencia.dto;

import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;

import java.util.ArrayList;
import java.util.List;

public class PlanEstudiosDTO {
    private String nombre;
    private List<MateriaDTO> materias = new ArrayList<>();

    public PlanEstudiosDTO() { }

    public PlanEstudiosDTO(String nombre, List<MateriaDTO> materias) {
        this.nombre = nombre;
        this.materias = new ArrayList<>(materias);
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
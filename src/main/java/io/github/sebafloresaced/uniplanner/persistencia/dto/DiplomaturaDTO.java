package io.github.sebafloresaced.uniplanner.persistencia.dto;

import java.util.ArrayList;
import java.util.List;

public class DiplomaturaDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private List<String> materiasRequeridas = new ArrayList<>();

    public DiplomaturaDTO() { }

    public DiplomaturaDTO(String codigo, String nombre, String descripcion, List<String> materiasRequeridas) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.materiasRequeridas = new ArrayList<>(materiasRequeridas);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<String> getMateriasRequeridas() {
        return materiasRequeridas;
    }

    public void setMateriasRequeridas(List<String> materiasRequeridas) {
        this.materiasRequeridas = new ArrayList<>(materiasRequeridas);
    }
}
package io.github.sebafloresaced.uniplanner.persistencia.dto;

import io.github.sebafloresaced.uniplanner.modelo.TipoMateria;

import java.util.ArrayList;
import java.util.List;

public class MateriaDTO {
    private String codigo;
    private String nombre;
    private int anio;
    private int cuatrimestre;
    private int horasSemanales;
    private TipoMateria tipo = TipoMateria.OBLIGATORIA;
    private List<String> correlativas = new ArrayList<>();

    public MateriaDTO() { }

    public MateriaDTO(String codigo, String nombre, int anio, int cuatrimestre, int horasSemanales, List<String> correlativas) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
        this.horasSemanales = horasSemanales;
        this.correlativas = new ArrayList<>(correlativas);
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

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getCuatrimestre() {
        return cuatrimestre;
    }

    public void setCuatrimestre(int cuatrimestre) {
        this.cuatrimestre = cuatrimestre;
    }

    public int getHorasSemanales() {
        return horasSemanales;
    }

    public void setHorasSemanales(int horasSemanales) {
        this.horasSemanales = horasSemanales;
    }

    public List<String> getCorrelativas() {
        return correlativas;
    }

    public void setCorrelativas(List<String> correlativas) {
        this.correlativas = new ArrayList<>(correlativas);
    }

    public TipoMateria getTipo() {
        return tipo;
    }

    public void setTipo(TipoMateria tipo) {
        this.tipo = tipo;
    }

}

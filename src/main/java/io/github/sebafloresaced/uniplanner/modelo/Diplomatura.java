package io.github.sebafloresaced.uniplanner.modelo;

import java.util.Set;

public final class Diplomatura {
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private final Set<Materia> materiasRequeridas;

    Diplomatura(String codigo, String nombre, String descripcion, Set<Materia> materiasRequeridas) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("El código de la diplomatura no puede estar vacío");

        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre de la diplomatura no puede estar vacío");

        if (descripcion == null || descripcion.isBlank())
            throw new IllegalArgumentException("La descripción no puede estar vacía");

        if (materiasRequeridas == null || materiasRequeridas.isEmpty())
            throw new IllegalArgumentException("La diplomatura debe tener al menos una materia");

        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.materiasRequeridas = Set.copyOf(materiasRequeridas);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Set<Materia> getMateriasRequeridas() {
        return materiasRequeridas;
    }

    public int getCantidadMateriasRequeridas() {
        return materiasRequeridas.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Diplomatura otra)) return false;
        return codigo.equals(otra.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
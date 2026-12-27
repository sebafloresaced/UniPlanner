package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException;
import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException;

import java.util.HashSet;
import java.util.Set;

public class Materia implements Cloneable {
    private final String codigo;
    private final String nombre;
    private final int anio;
    private final int cuatrimestre;
    private final int horasSemanales;
    private Set<Materia> correlativas = new HashSet<>();

    public Materia(String codigo, String nombre, int anio, int cuatrimestre, int horasSemanales) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("El código de la materia no puede estar vacío");

        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre de la materia no puede estar vacío");

        if (anio <= 0)
            throw new IllegalArgumentException("El año debe ser positivo");

        if (cuatrimestre != 1 && cuatrimestre != 2)
            throw new IllegalArgumentException("El cuatrimestre debe ser 1 o 2");

        if (horasSemanales <= 0)
            throw new IllegalArgumentException("La cantidad de horas semanales debe ser positiva");

        this.codigo = codigo;
        this.nombre = nombre;
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
        this.horasSemanales = horasSemanales;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Materia)) return false;
        Materia m = (Materia) o;
        return codigo.equals(m.getCodigo());
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    void agregarCorrelativa(Materia materia) throws CorrelativaDuplicadaException, CorrelativaCircularException {
        if (correlativas.contains(materia)) {
            throw new CorrelativaDuplicadaException("La materia ya contiene esta correlativa");
        }
        if (materia.dependeDe(this)) {
            throw new CorrelativaCircularException("La materia no puede tener esta correlativa");
        }
        correlativas.add(materia);
    }

    private boolean dependeDe(Materia materia) {
        if (this.equals(materia)) return true;
        for (Materia correlativa : correlativas) {
            if (correlativa.dependeDe(materia)) return true;
        }
        return false;
    }

    @Override
    public Materia clone() {
        try {
            Materia clon = (Materia) super.clone();
            clon.correlativas = new HashSet<>();
            return clon;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    void bloquearCorrelativas() {
        correlativas = Set.copyOf(correlativas);
    }

    // Getters
    public String getCodigo() {
        return codigo;
    }

    public Set<Materia> getCorrelativas() {
        return Set.copyOf(correlativas);
    }

    public String getNombre() {
        return nombre;
    }

    public int getAnio() {
        return anio;
    }

    public int getCuatrimestre() {
        return cuatrimestre;
    }

    public int getHorasSemanales() {
        return horasSemanales;
    }
}

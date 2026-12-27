package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PlanEstudios {
    private final String nombre;
    private final Map<String, Materia> materias = new HashMap<>(); // Código - Materia
    private boolean cerrado = false;

    public PlanEstudios(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del plan no puede estar vacío");
        this.nombre = nombre;
    }

    public void agregarMateria(Materia materia) {
        Objects.requireNonNull(materia, "La materia no puede ser nula");
        if (cerrado) throw new PlanCerradoException("No se puede modificar un plan de estudios cerrado");
        String codigo = materia.getCodigo();
        if (materias.containsKey(codigo))
            throw new MateriaDuplicadaException("Esa materia ya está en el plan de estudios");
        materias.put(codigo, materia.clone());
    }

    public Materia buscarMateria(String codigo) {
        Materia materia = materias.get(codigo);
        if (materia == null)
            throw new MateriaNoEncontradaException("No existe una materia con el código " + codigo);
        return materia;
    }

    public void agregarCorrelativa(String codigoMateria, String codigoCorrelativa) {
        if (cerrado) throw new PlanCerradoException("No se puede modificar un plan de estudios cerrado");
        Materia materia = buscarMateria(codigoMateria);
        Materia correlativa = buscarMateria(codigoCorrelativa);
        materia.agregarCorrelativa(correlativa);
    }

    public void cerrarPlan() {
        if (materias.isEmpty())
            throw new IllegalStateException("No se puede cerrar un plan sin materias");
        for (Materia materia : materias.values())
            materia.bloquearCorrelativas();
        cerrado = true;
    }

    public boolean estaCerrado() {
        return cerrado;
    }

    private void verificarModificable() {
        if (cerrado)
            throw new PlanCerradoException("El plan de estudios está cerrado");
    }

    // Getters
    public List<Materia> getMaterias() {
        return List.copyOf(materias.values());
    }

    public int getCantidadMaterias() {
        return materias.size();
    }

    public String getNombre() {
        return nombre;
    }
}

package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException;
import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlanEstudios {
    private final String nombre;
    private final Map<String, Materia> materias = new HashMap<>(); // Código - Materia

    public PlanEstudios(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del plan no puede estar vacío");
        this.nombre = nombre;
    }

    public void agregarMateria(Materia materia) {
        if (materia == null) return;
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

    public void agregarCorrelativa(String codigoMateria, String codigoCorrelativa)
                throws CorrelativaCircularException, CorrelativaDuplicadaException, MateriaNoEncontradaException {
        Materia materia = buscarMateria(codigoMateria);
        Materia correlativa = buscarMateria(codigoCorrelativa);
        materia.agregarCorrelativa(correlativa);
    }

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

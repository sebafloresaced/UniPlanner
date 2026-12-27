package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Agrupa materias por código y establece sus requisitos de cursada.
 * <p>Primero se agregan las materias, luego las correlativas y finalmente se llama a {@link
 * #cerrarPlan()}. Un plan cerrado puede compartirse entre varios historiales.</p>
 */
public class PlanEstudios {
    /** Nombre del plan. */
    private final String nombre;
    /** Copias de las materias indexadas por código. */
    private final Map<String, Materia> materias = new HashMap<>(); // Código - Materia
    /** Indica si terminó la edición del plan. */
    private boolean cerrado = false;

    /**
     * Crea un plan vacío y abierto.
     *
     * @param nombre denominación del plan
     * @throws IllegalArgumentException si el nombre es nulo o está en blanco
     */
    public PlanEstudios(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del plan no puede estar vacío");
        this.nombre = nombre;
    }

    /**
     * Incorpora una copia sin correlativas mediante {@link Materia#clone()}.
     *
     * @param materia materia de origen
     * @throws io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException si el plan ya se
     *         cerró
     * @throws NullPointerException si la materia es nula
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaDuplicadaException si el código
     *         ya existe en el plan
     */
    public void agregarMateria(Materia materia) {
        verificarModificable();
        Objects.requireNonNull(materia, "La materia no puede ser nula");
        String codigo = materia.getCodigo();
        if (materias.containsKey(codigo))
            throw new MateriaDuplicadaException("Esa materia ya está en el plan de estudios");
        materias.put(codigo, materia.clone());
    }

    /**
     * Busca por código exacto.
     *
     * @param codigo código de la materia en el plan
     * @return la instancia que pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     */
    public Materia buscarMateria(String codigo) {
        Materia materia = materias.get(codigo);
        if (materia == null)
            throw new MateriaNoEncontradaException("No existe una materia con el código " + codigo);
        return materia;
    }

    /**
     * Establece un requisito directo. Por ejemplo, {@code agregarCorrelativa("B", "A")} indica que B
     * requiere A.
     *
     * @param codigoMateria código de la materia que exige el requisito
     * @param codigoCorrelativa código de la materia requerida
     * @throws io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException si el plan ya se
     *         cerró
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si falta
     *         alguno de los códigos en el plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException si la
     *         correlativa ya figura como requisito directo
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException si la
     *         relación produce un ciclo directo o indirecto
     */
    public void agregarCorrelativa(String codigoMateria, String codigoCorrelativa) {
        verificarModificable();
        Materia materia = buscarMateria(codigoMateria);
        Materia correlativa = buscarMateria(codigoCorrelativa);
        materia.agregarCorrelativa(correlativa);
    }

    /**
     * Bloquea las correlativas e impide agregar más materias o requisitos.
     *
     * @throws IllegalStateException si el plan está vacío
     */
    public void cerrarPlan() {
        if (materias.isEmpty())
            throw new IllegalStateException("No se puede cerrar un plan sin materias");
        for (Materia materia : materias.values())
            materia.bloquearCorrelativas();
        cerrado = true;
    }

    /**
     * Indica si el plan está cerrado.
     *
     * @return {@code true} si el plan está cerrado
     */
    public boolean estaCerrado() {
        return cerrado;
    }

    /**
     * Comprueba que todavía se pueda editar el plan.
     *
     * @throws io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException si el plan ya se
     *         cerró
     */
    private void verificarModificable() {
        if (cerrado)
            throw new PlanCerradoException("El plan de estudios está cerrado");
    }

    // Getters
    /**
     * Devuelve una lista inmodificable de las materias del plan, sin orden garantizado.
     *
     * @return una lista inmodificable de las materias del plan, sin orden garantizado
     */
    public List<Materia> getMaterias() {
        return List.copyOf(materias.values());
    }

    /**
     * Devuelve la cantidad de materias del plan.
     *
     * @return la cantidad de materias del plan
     */
    public int getCantidadMaterias() {
        return materias.size();
    }

    /**
     * Devuelve el nombre del plan.
     *
     * @return el nombre del plan
     */
    public String getNombre() {
        return nombre;
    }
}

package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException;
import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Describe una materia del plan. Dos materias con el mismo código son iguales aunque difieran
 * sus demás datos.
 * <p>Las correlativas dependen del plan. El progreso de cada estudiante se registra por separado
 * en {@link SituacionAcademica}.</p>
 */
public class Materia implements Cloneable {
    /** Identificador de la materia dentro de un plan. */
    private final String codigo;
    /** Nombre de la asignatura. */
    private final String nombre;
    /** Año sugerido de cursada. */
    private final int anio;
    /** Cuatrimestre sugerido, 1 o 2. */
    private final int cuatrimestre;
    /** Carga horaria semanal. */
    private final int horasSemanales;
    /** Requisitos directos que se bloquean al cerrar el plan. */
    private Set<Materia> correlativas = new HashSet<>();
    private final TipoMateria tipo;

    public Materia(String codigo, String nombre, int anio, int cuatrimestre, int horasSemanales) {
        this(codigo, nombre, anio, cuatrimestre, horasSemanales, TipoMateria.OBLIGATORIA);
    }

    /**
     * Crea una materia sin correlativas.
     *
     * @param codigo identificador único dentro del plan
     * @param nombre denominación de la materia
     * @param anio año de cursada sugerido, a partir de 1
     * @param cuatrimestre primer o segundo cuatrimestre (1 o 2)
     * @param horasSemanales carga horaria semanal positiva
     * @throws IllegalArgumentException si el código o el nombre son nulos o están en blanco, si el
     *         año o las horas no son positivos o si el cuatrimestre es distinto de 1 y 2
     */
    public Materia(String codigo, String nombre, int anio, int cuatrimestre, int horasSemanales, TipoMateria tipo) {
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
        this.tipo = Objects.requireNonNull(tipo, "El tipo de materia no puede ser nulo");
    }

    /**
     * Compara la identidad por código.
     *
     * @param o objeto que se compara, posiblemente nulo
     * @return {@code true} si el objeto es una materia con el mismo código
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Materia)) return false;
        Materia m = (Materia) o;
        return codigo.equals(m.getCodigo());
    }

    /**
     * Devuelve el valor hash del código usado en la comparación de igualdad.
     *
     * @return el valor hash del código usado en la comparación de igualdad
     */
    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    /**
     * Agrega un requisito directo mientras las correlativas estén abiertas.
     *
     * @param materia requisito que se incorpora
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException si la
     *         relación produce un ciclo directo o indirecto
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException si la
     *         correlativa ya figura como requisito directo
     * @throws NullPointerException si la materia es nula
     * @throws UnsupportedOperationException si se intenta modificar el conjunto bloqueado
     */
    void agregarCorrelativa(Materia materia) throws CorrelativaDuplicadaException, CorrelativaCircularException {
        if (correlativas.contains(materia)) {
            throw new CorrelativaDuplicadaException("La materia ya contiene esta correlativa");
        }
        if (materia.dependeDe(this)) {
            throw new CorrelativaCircularException("La materia no puede tener esta correlativa");
        }
        correlativas.add(materia);
    }

    /**
     * Recorre los requisitos para detectar si un nuevo vínculo cerraría un ciclo.
     *
     * @param materia materia que se consulta
     * @return {@code true} si los códigos coinciden o existe un camino hasta la materia
     */
    private boolean dependeDe(Materia materia) {
        if (this.equals(materia)) return true;
        for (Materia correlativa : correlativas) {
            if (correlativa.dependeDe(materia)) return true;
        }
        return false;
    }

    /**
     * Copia los datos descriptivos para reutilizar la materia en otro plan.
     *
     * @return otra instancia con el mismo código y un conjunto vacío de correlativas modificable
     *         durante la configuración
     */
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

    /**
     * Fija el conjunto de requisitos directos al cerrar el plan.
     */
    void bloquearCorrelativas() {
        correlativas = Set.copyOf(correlativas);
    }

    // Getters
    /**
     * Devuelve el código que identifica la materia.
     *
     * @return el código que identifica la materia
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve una copia inmodificable de las correlativas directas.
     *
     * @return una copia inmodificable de las correlativas directas
     */
    public Set<Materia> getCorrelativas() {
        return Set.copyOf(correlativas);
    }

    /**
     * Devuelve el nombre de la materia.
     *
     * @return el nombre de la materia
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el año sugerido en el plan.
     *
     * @return el año sugerido en el plan
     */
    public int getAnio() {
        return anio;
    }

    /**
     * Devuelve el cuatrimestre sugerido (1 o 2).
     *
     * @return el cuatrimestre sugerido (1 o 2)
     */
    public int getCuatrimestre() {
        return cuatrimestre;
    }

    /**
     * Devuelve la cantidad de horas semanales de cursada.
     *
     * @return la cantidad de horas semanales de cursada
     */
    public int getHorasSemanales() {
        return horasSemanales;
    }

    public TipoMateria getTipo() {
        return tipo;
    }

    public boolean esOptativa() {
        return tipo == TipoMateria.OPTATIVA;
    }

    public boolean esObligatoria() {
        return tipo == TipoMateria.OBLIGATORIA;
    }

    public int getCreditos() {
        return horasSemanales;
    }

}

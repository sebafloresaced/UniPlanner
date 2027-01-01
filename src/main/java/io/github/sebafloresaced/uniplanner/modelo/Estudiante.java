package io.github.sebafloresaced.uniplanner.modelo;

import java.time.LocalDate;
import java.util.List;

/**
 * Identifica al estudiante por su legajo y delega sus operaciones en un {@link
 * HistorialAcademico} propio. Dos estudiantes pueden compartir el plan y progresar de forma
 * independiente.
 */
public class Estudiante {
    /** Nombre de pila. */
    private final String nombre;
    /** Apellido del estudiante. */
    private final String apellido;
    /** Identificador que determina la igualdad entre estudiantes. */
    private final String legajo;
    /** Progreso individual en el plan elegido. */
    private final HistorialAcademico historialAcademico;

    /**
     * Crea un estudiante con todas las materias sin iniciar.
     *
     * @param nombre nombre de pila
     * @param apellido apellido del estudiante
     * @param legajo identificador del estudiante
     * @param planEstudios plan cerrado que define las materias y sus correlativas
     * @throws IllegalArgumentException si el nombre, el apellido o el legajo son nulos o están en
     *         blanco
     * @throws NullPointerException si el plan es nulo
     * @throws IllegalStateException si el plan sigue abierto
     */
    public Estudiante(String nombre, String apellido, String legajo, PlanEstudios planEstudios) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        if (apellido == null || apellido.isBlank())
            throw new IllegalArgumentException("El apellido no puede estar vacío");
        if (legajo == null || legajo.isBlank())
            throw new IllegalArgumentException("El legajo no puede estar vacío");

        this.nombre = nombre;
        this.apellido = apellido;
        this.legajo = legajo;
        this.historialAcademico = new HistorialAcademico(planEstudios);
    }

    // Delegación
    /**
     * Inicia la cursada.
     *
     * @param codigo código de la materia en el plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException si
     *         falta aprobar una cursada requerida
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia ya se inició
     */
    public void iniciarCursada(String codigo) {
        historialAcademico.iniciarCursada(codigo);
    }

    /**
     * Aprueba la cursada y deja pendiente el examen final.
     *
     * @param codigo código de la materia en el plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     */
    public void regularizar(String codigo) {
        historialAcademico.regularizar(codigo);
    }

    /**
     * Registra un intento de final. Una nota de 4 o más aprueba la materia y puede confirmar
     * promociones pendientes en cadena.
     *
     * @param codigo código de la materia en el plan
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha del examen
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException si
     *         falta aprobar alguna correlativa
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está regularizada
     * @throws IllegalArgumentException si la nota es inválida, el examen precede a la aprobación de
     *         alguna correlativa o un final aprobado es anterior a un aplazo registrado
     * @throws NullPointerException si la fecha es nula
     */
    public void registrarFinal(String codigo, double nota, LocalDate fecha) {
        historialAcademico.registrarFinal(codigo, nota, fecha);
    }

    /**
     * Devuelve la materia al estado sin iniciar para permitir otra cursada.
     *
     * @param codigo código de la materia en el plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     */
    public void desaprobarCursada(String codigo) {
        historialAcademico.desaprobarCursada(codigo);
    }

    /**
     * Registra una promoción. Si faltan correlativas, queda pendiente. Cuando todas están aprobadas,
     * la fecha efectiva es la más reciente entre la promoción y las aprobaciones requeridas. Puede
     * confirmar otras promociones en cadena.
     *
     * @param codigo código de la materia en el plan
     * @param nota calificación finita entre 0 y 10, inclusive
     * @param fecha fecha original de la promoción
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     * @throws io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException si la
     *         materia no está en curso
     * @throws IllegalArgumentException si la nota no es finita o queda fuera del intervalo de 0 a 10
     * @throws NullPointerException si la fecha es nula
     */
    public void promocionar(String codigo, double nota, LocalDate fecha) {
        historialAcademico.promocionar(codigo, nota, fecha);
    }

    /**
     * Promedia las aprobaciones y cada intento de final desaprobado. Excluye las promociones
     * pendientes.
     *
     * @return la media aritmética o cero si todavía no hay notas computables
     */
    public double getPromedioConAplazos() {
        return historialAcademico.getPromedioConAplazos();
    }

    /**
     * Promedia una nota por materia aprobada, ya sea por final o por promoción confirmada.
     *
     * @return la media aritmética o cero si no hay materias aprobadas
     */
    public double getPromedioSinAplazos() {
        return historialAcademico.getPromedioSinAplazos();
    }

    /**
     * Cuenta las materias regularizadas, incluso si falta aprobar alguna correlativa.
     *
     * @return la cantidad de finales pendientes, estén o no habilitados
     * @see #getFinalesHabilitados()
     */
    public int getCantidadFinalesPendientes() {
        return historialAcademico.getCantidadFinalesPendientes();
    }

    /**
     * Devuelve la lista inmodificable de materias cuya cursada puede iniciarse.
     *
     * @return la lista inmodificable de materias cuya cursada puede iniciarse
     */
    public List<Materia> getMateriasHabilitadas() {
        return historialAcademico.getMateriasHabilitadas();
    }

    /**
     * Devuelve la lista inmodificable de materias regularizadas con todas las correlativas
     * aprobadas.
     *
     * @return la lista inmodificable de materias regularizadas con todas las correlativas aprobadas
     */
    public List<Materia> getFinalesHabilitados() {
        return historialAcademico.getFinalesHabilitados();
    }

    /**
     * Devuelve la lista inmodificable de materias con promoción aún sin confirmar.
     *
     * @return la lista inmodificable de materias con promoción aún sin confirmar
     */
    public List<Materia> getPromocionesPendientes() {
        return historialAcademico.getPromocionesPendientes();
    }

    /**
     * Devuelve el porcentaje de materias aprobadas sobre el total del plan, entre 0 y 100.
     *
     * @return el porcentaje de materias aprobadas sobre el total del plan, entre 0 y 100
     */
    public double getPorcentajeAvance() {
        return historialAcademico.getPorcentajeAvance();
    }

    // Getters
    /**
     * Devuelve el nombre de pila.
     *
     * @return el nombre de pila
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el apellido.
     *
     * @return el apellido
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Devuelve el legajo del estudiante.
     *
     * @return el legajo del estudiante
     */
    public String getLegajo() {
        return legajo;
    }

    /**
     * Devuelve el nombre y el apellido separados por un espacio.
     *
     * @return el nombre y el apellido separados por un espacio
     */
    public String getNombreCompleto() {
        return getNombre() + " " + getApellido();
    }

    /**
     * Devuelve el plan cerrado asociado al historial.
     *
     * @return el plan cerrado asociado al historial
     */
    public PlanEstudios getPlanEstudios() {
        return historialAcademico.getPlanEstudios();
    }

    /**
     * Compara la identidad por legajo.
     *
     * @param o objeto que se compara, posiblemente nulo
     * @return {@code true} si el objeto es un estudiante con el mismo legajo
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Estudiante)) return false;
        Estudiante estudiante = (Estudiante) o;
        return legajo.equals(estudiante.legajo);
    }

    /**
     * Devuelve el valor hash del legajo usado en la comparación de igualdad.
     *
     * @return el valor hash del legajo usado en la comparación de igualdad
     */
    @Override
    public int hashCode() {
        return legajo.hashCode();
    }

    /**
     * Devuelve el nombre completo seguido del legajo.
     *
     * @return el nombre completo seguido del legajo
     */
    @Override
    public String toString() {
        return getNombreCompleto() + " - Legajo: " + legajo;
    }

    /**
     * Devuelve la cantidad de materias aprobadas por final o promoción confirmada.
     *
     * @return la cantidad de materias aprobadas por final o promoción confirmada
     */
    public int getCantidadMateriasAprobadas() {
        return historialAcademico.getCantidadMateriasAprobadas();
    }

    /**
     * Consulta si el estudiante puede iniciar la cursada.
     *
     * @param codigo código de la materia en el plan
     * @return {@code true} si la materia está sin iniciar y las cursadas requeridas están aprobadas
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     */
    public boolean puedeCursar(String codigo) {
        return historialAcademico.puedeCursar(codigo);
    }

    /**
     * Consulta si el final está habilitado.
     *
     * @param codigo código de la materia en el plan
     * @return {@code true} si la materia está regularizada y todas sus correlativas están aprobadas
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     */
    public boolean puedeRendirFinal(String codigo) {
        return historialAcademico.puedeRendirFinal(codigo);
    }

    // Consultas sobre diplomaturas
    public boolean cumpleRequisitosDiplomatura(String codigo) {
        return historialAcademico.cumpleRequisitosDiplomatura(codigo);
    }

    public double getPorcentajeAvanceDiplomatura(String codigo) {
        return historialAcademico.getPorcentajeAvanceDiplomatura(codigo);
    }

    public List<Materia> getMateriasPendientesDiplomatura(String codigo) {
        return historialAcademico.getMateriasPendientesDiplomatura(codigo);
    }

    public List<Diplomatura> getDiplomaturasCompletadas() {
        return historialAcademico.getDiplomaturasCompletadas();
    }

    public List<Diplomatura> getDiplomaturasPendientes() {
        return historialAcademico.getDiplomaturasPendientes();
    }
}

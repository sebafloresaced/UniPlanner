package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException;
import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroEvaluacion;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.DoubleStream;

/**
 * Coordina el progreso de un estudiante en un plan cerrado. Cada materia tiene una {@link
 * SituacionAcademica} independiente.
 * <p>Para cursar alcanza con tener aprobadas las cursadas de las correlativas. Para rendir un
 * final se exige la aprobación completa de cada una.</p>
 * <p>Al registrar un final o una promoción, las confirmaciones en cadena se realizan en una
 * copia de trabajo. Si la operación falla, se conservan las situaciones originales.</p>
 */
public class HistorialAcademico implements Cloneable {
    /** Plan cerrado que se comparte al clonar el historial. */
    private final PlanEstudios planEstudios;
    /** Progreso por materia. Se reemplaza al completar una operación atómica. */
    private Map<Materia, SituacionAcademica> situaciones = new HashMap<>();

    /**
     * Inicializa una situación sin iniciar por cada materia.
     *
     * @param planEstudios plan cerrado que define las materias y sus correlativas
     * @throws NullPointerException si el plan es nulo
     * @throws IllegalStateException si el plan sigue abierto
     */
    public HistorialAcademico(PlanEstudios planEstudios) {
        this.planEstudios = Objects.requireNonNull(planEstudios);
        if (!planEstudios.estaCerrado())
            throw new IllegalStateException("El plan de estudios debe estar cerrado");
        for (Materia materia : planEstudios.getMaterias()) {
            situaciones.put(materia, new SituacionAcademica());
        }
    }

    // Getters
    /**
     * Devuelve el plan cerrado asociado al historial.
     *
     * @return el plan cerrado asociado al historial
     */
    public PlanEstudios getPlanEstudios() {
        return planEstudios;
    }

    // Validación de correlatividades
    /**
     * Comprueba los requisitos de cursada.
     *
     * @param materia materia que se consulta
     * @return {@code true} si todas las cursadas requeridas están aprobadas o no hay requisitos
     */
    private boolean tieneCorrelativasRegularizadas(Materia materia) {
        return materia.getCorrelativas().stream()
                .allMatch(c -> situaciones.get(c).tieneCursadaAprobada());
    }

    /**
     * Comprueba los requisitos de aprobación definitiva.
     *
     * @param materia materia que se consulta
     * @return {@code true} si todas las correlativas están aprobadas o no hay requisitos
     */
    private boolean tieneCorrelativasAprobadas(Materia materia) {
        return materia.getCorrelativas().stream()
                .allMatch(c -> situaciones.get(c).tieneMateriaAprobada());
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
        Materia materia = planEstudios.buscarMateria(codigo);
        return situaciones.get(materia).permiteIniciarCursada() && tieneCorrelativasRegularizadas(materia);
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
        Materia materia = planEstudios.buscarMateria(codigo);
        return situaciones.get(materia).permiteRendirFinal() && tieneCorrelativasAprobadas(materia);
    }

    // Operaciones académicas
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
    public void iniciarCursada(String codigo) throws CorrelativasInsuficientesException, TransicionInvalidaException {
        Materia materia = planEstudios.buscarMateria(codigo);
        if (!tieneCorrelativasRegularizadas(materia))
            throw new CorrelativasInsuficientesException("No cumple las correlativas necesarias para cursar");
        situaciones.get(materia).iniciarCursada();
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
    public void desaprobarCursada(String codigo) throws TransicionInvalidaException {
        obtenerSituacion(codigo).desaprobarCursada();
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
    public void regularizar(String codigo) throws TransicionInvalidaException {
        obtenerSituacion(codigo).regularizar();
    }

    /**
     * En la copia de trabajo, registra una promoción. Si faltan correlativas, queda pendiente.
     * Cuando todas están aprobadas, la fecha efectiva es la más reciente entre la promoción y las
     * aprobaciones requeridas. Puede confirmar otras promociones en cadena.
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
    private void promocionarInterno(String codigo, double nota, LocalDate fecha) {
        Materia materia = planEstudios.buscarMateria(codigo);
        SituacionAcademica situacion = situaciones.get(materia);
        Optional<LocalDate> fechaConfirmacion = Optional.empty();
        if (tieneCorrelativasAprobadas(materia)) {
            fechaConfirmacion = Optional.of(calcularFechaConfirmacion(materia, fecha));
        }
        situacion.promocionar(nota, fecha, fechaConfirmacion);
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia);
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
        ejecutarAtomicamente(copia -> copia.promocionarInterno(codigo, nota, fecha));
    }

    /**
     * En la copia de trabajo, registra un intento de final. Una nota de 4 o más aprueba la materia y
     * puede confirmar promociones pendientes en cadena.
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
    private void registrarFinalInterno(String codigo, double nota, LocalDate fecha) {
        Materia materia = planEstudios.buscarMateria(codigo);
        LocalDate ultimaFecha = getUltimaFechaAprobacionCorrelativas(materia).orElse(fecha);
        if (fecha.isBefore(ultimaFecha))
            throw new IllegalArgumentException("El final no puede ser anterior a la aprobación de sus correlativas");
        SituacionAcademica situacion = situaciones.get(materia);
        situacion.registrarFinal(nota, fecha);
        if (situacion.tieneMateriaAprobada())
            confirmarPromocionesPendientes(materia);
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
        ejecutarAtomicamente(copia -> copia.registrarFinalInterno(codigo, nota, fecha));
    }

    /**
     * Confirma las promociones que dependían de la materia recién aprobada y propaga cada nueva
     * aprobación a sus dependientes.
     *
     * @param aprobada materia cuya aprobación desencadena el recorrido
     */
    private void confirmarPromocionesPendientes(Materia aprobada) {
        for (Materia materia : situaciones.keySet()) {
            SituacionAcademica situacion = situaciones.get(materia);
            if (situacion.tienePromocionPendiente()
                    && materia.getCorrelativas().contains(aprobada)
                    && tieneCorrelativasAprobadas(materia)) {
                LocalDate fechaPromocion = situacion.getFechaPromocion().orElseThrow();
                LocalDate fechaConfirmacion = calcularFechaConfirmacion(materia, fechaPromocion);
                situacion.confirmarPromocion(fechaConfirmacion);
                confirmarPromocionesPendientes(materia);
            }
        }
    }

    /**
     * Determina cuándo se completaron los requisitos de aprobación.
     *
     * @param materia materia que se consulta
     * @return la fecha efectiva más reciente o un opcional vacío si no hay correlativas
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException si
     *         falta aprobar alguna correlativa
     */
    private Optional<LocalDate> getUltimaFechaAprobacionCorrelativas(Materia materia) {
        LocalDate ultimaFecha = null;
        for (Materia correlativa : materia.getCorrelativas()) {
            SituacionAcademica situacion = situaciones.get(correlativa);
            LocalDate fecha = situacion.getFechaAprobacion()
                    .orElseThrow(() -> new CorrelativasInsuficientesException("La correlativa no está aprobada"));
            if (ultimaFecha == null || fecha.isAfter(ultimaFecha))
                ultimaFecha = fecha;
        }
        return Optional.ofNullable(ultimaFecha);
    }

    /**
     * Calcula el primer día en que pueden coexistir la promoción y todas las aprobaciones
     * requeridas.
     *
     * @param materia materia que se consulta
     * @param fechaPromocion fecha original de promoción
     * @return la fecha más tardía entre la promoción y las aprobaciones de sus correlativas
     * @throws io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException si
     *         falta aprobar alguna correlativa
     */
    private LocalDate calcularFechaConfirmacion(Materia materia, LocalDate fechaPromocion) {
        LocalDate ultimaFecha = getUltimaFechaAprobacionCorrelativas(materia).orElse(fechaPromocion);
        if (ultimaFecha.isAfter(fechaPromocion))
            return ultimaFecha;
        return fechaPromocion;
    }

    /**
     * Consulta la aprobación efectiva de una materia.
     *
     * @param codigo código de la materia en el plan
     * @return la fecha del final aprobado o de confirmación de la promoción, o un opcional vacío si
     *         la materia aún no está aprobada
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     */
    public Optional<LocalDate> getFechaAprobacion(String codigo) {
        return obtenerSituacion(codigo).getFechaAprobacion();
    }

    // Consultas
    /**
     * Devuelve la lista inmodificable de materias cuya cursada puede iniciarse.
     *
     * @return la lista inmodificable de materias cuya cursada puede iniciarse
     */
    public List<Materia> getMateriasHabilitadas() {
        return situaciones.keySet().stream()
                .filter(materia -> puedeCursar(materia.getCodigo()))
                .toList();
    }

    /**
     * Devuelve la lista inmodificable de materias aprobadas por final o promoción confirmada.
     *
     * @return la lista inmodificable de materias aprobadas por final o promoción confirmada
     */
    public List<Materia> getMateriasAprobadas() {
        return situaciones.entrySet().stream()
                .filter(entrada -> entrada.getValue().tieneMateriaAprobada())
                .map(Map.Entry::getKey)
                .toList();
    }

    /**
     * Devuelve la lista inmodificable de materias regularizadas con todas las correlativas
     * aprobadas.
     *
     * @return la lista inmodificable de materias regularizadas con todas las correlativas aprobadas
     */
    public List<Materia> getFinalesHabilitados() {
        return situaciones.keySet().stream()
                .filter(materia -> puedeRendirFinal(materia.getCodigo()))
                .toList();
    }

    /**
     * Devuelve la lista inmodificable de materias con promoción aún sin confirmar.
     *
     * @return la lista inmodificable de materias con promoción aún sin confirmar
     */
    public List<Materia> getPromocionesPendientes() {
        return situaciones.keySet().stream()
                .filter(materia -> situaciones.get(materia).tienePromocionPendiente())
                .toList();
    }

    /**
     * Devuelve la lista inmodificable de todos los intentos de final, del más antiguo al más
     * reciente.
     *
     * @return la lista inmodificable de todos los intentos de final, del más antiguo al más reciente
     */
    public List<RegistroFinal> getFinalesRendidos() {
        return situaciones.values().stream()
                .flatMap(situacion -> situacion.getFinales().stream())
                .sorted(Comparator.comparing(RegistroFinal::getFecha))
                .toList();
    }

    // Estadísticas
    /**
     * Devuelve la cantidad de materias aprobadas por final o promoción confirmada.
     *
     * @return la cantidad de materias aprobadas por final o promoción confirmada
     */
    public int getCantidadMateriasAprobadas() {
        return (int) situaciones.values().stream()
                .filter(SituacionAcademica::tieneMateriaAprobada)
                .count();
    }

    /**
     * Cuenta las materias regularizadas, incluso si falta aprobar alguna correlativa.
     *
     * @return la cantidad de finales pendientes, estén o no habilitados
     * @see #getFinalesHabilitados()
     */
    public int getCantidadFinalesPendientes() {
        return (int) situaciones.values().stream()
                .filter(SituacionAcademica::permiteRendirFinal)
                .count();
    }

    /**
     * Devuelve el porcentaje de materias aprobadas sobre el total del plan, entre 0 y 100.
     *
     * @return el porcentaje de materias aprobadas sobre el total del plan, entre 0 y 100
     */
    public double getPorcentajeAvance() {
        return 100.0 * getCantidadMateriasAprobadas() / situaciones.size();
    }

    /**
     * Calcula la media sin contar dos veces los finales aprobados.
     *
     * @param incluirAplazos indica si cada final desaprobado aporta una nota adicional
     * @return el promedio o cero cuando no hay notas computables
     */
    private double calcularPromedio(boolean incluirAplazos) {
        DoubleStream aprobadas = situaciones.values().stream()
                .map(SituacionAcademica::getEvaluacionAprobada)
                .flatMap(Optional::stream)
                .mapToDouble(RegistroEvaluacion::getNota);

        if (!incluirAplazos)
            return aprobadas.average().orElse(0.0);

        DoubleStream aplazos = situaciones.values().stream()
                .flatMap(situacion -> situacion.getFinales().stream())
                .filter(registro -> !registro.estaAprobada())
                .mapToDouble(RegistroFinal::getNota);

        return DoubleStream.concat(aprobadas, aplazos)
                .average()
                .orElse(0.0);
    }

    /**
     * Promedia las aprobaciones y cada intento de final desaprobado. Excluye las promociones
     * pendientes.
     *
     * @return la media aritmética o cero si todavía no hay notas computables
     */
    public double getPromedioConAplazos() {
        return calcularPromedio(true);
    }

    /**
     * Promedia una nota por materia aprobada, ya sea por final o por promoción confirmada.
     *
     * @return la media aritmética o cero si no hay materias aprobadas
     */
    public double getPromedioSinAplazos() {
        return calcularPromedio(false);
    }

    /**
     * Devuelve la cantidad de finales desaprobados de todas las materias.
     *
     * @return la cantidad de finales desaprobados de todas las materias
     */
    public int getCantidadTotalAplazos() {
        return situaciones.values().stream()
                .mapToInt(SituacionAcademica::getCantidadAplazos)
                .sum();
    }

    // Auxiliar
    /**
     * Localiza el progreso de una materia del plan.
     *
     * @param codigo código de la materia en el plan
     * @return la situación del estudiante en esa materia
     * @throws io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException si el
     *         código no pertenece al plan
     */
    private SituacionAcademica obtenerSituacion(String codigo) {
        return situaciones.get(planEstudios.buscarMateria(codigo));
    }

    /**
     * Copia el historial conservando el plan cerrado y sus materias.
     *
     * @return un historial con mapa y situaciones independientes
     */
    @Override
    public HistorialAcademico clone() {
        try {
            HistorialAcademico clon = (HistorialAcademico) super.clone();
            clon.situaciones = new HashMap<>();
            for (Map.Entry<Materia, SituacionAcademica> entrada : situaciones.entrySet()) {
                clon.situaciones.put(entrada.getKey(), entrada.getValue().clone());
            }
            return clon;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Ejecuta la operación en una copia y reemplaza las situaciones solo si termina sin excepciones.
     * Esta estrategia no sincroniza accesos concurrentes.
     *
     * @param operacion acción que modifica exclusivamente la copia de trabajo
     */
    private void ejecutarAtomicamente(Consumer<HistorialAcademico> operacion) {
        HistorialAcademico copia = this.clone();
        operacion.accept(copia);
        this.situaciones = copia.situaciones;
    }

    // Consultas sobre Optativas
    public int getCreditosOptativosAprobados() {
        return getMateriasAprobadas().stream()
                .filter(Materia::esOptativa)
                .mapToInt(Materia::getCreditos)
                .sum();
    }

    public int getCreditosOptativosPendientes() {
        return Math.max(0, planEstudios.getCreditosOptativosRequeridos()
                - getCreditosOptativosAprobados());
    }

    public boolean cumpleCreditosOptativos() {
        return getCreditosOptativosPendientes() == 0;
    }

    public List<Materia> getOptativasHabilitadas() {
        return getMateriasHabilitadas().stream()
                .filter(Materia::esOptativa)
                .toList();
    }

    // Consultas sobre diplomaturas
    public boolean cumpleRequisitosDiplomatura(String codigo) {
        Diplomatura diplomatura = planEstudios.buscarDiplomatura(codigo);
        return diplomatura.getMateriasRequeridas().stream()
                .allMatch(m -> situaciones.get(m).tieneMateriaAprobada());
    }

    public double getPorcentajeAvanceDiplomatura(String codigo) {
        Diplomatura diplomatura = planEstudios.buscarDiplomatura(codigo);
        Set<Materia> requeridas = diplomatura.getMateriasRequeridas();
        long aprobadas = requeridas.stream()
                .filter(m -> situaciones.get(m).tieneMateriaAprobada())
                .count();

        return 100.0 * aprobadas / requeridas.size();
    }

    public List<Materia> getMateriasPendientesDiplomatura(String codigo) {
        Diplomatura diplomatura = planEstudios.buscarDiplomatura(codigo);
        return diplomatura.getMateriasRequeridas().stream()
                .filter(m -> !situaciones.get(m).tieneMateriaAprobada())
                .toList();
    }

    public List<Diplomatura> getDiplomaturasCompletadas() {
        return planEstudios.getDiplomaturas().stream()
                .filter(d -> cumpleRequisitosDiplomatura(d.getCodigo()))
                .toList();
    }

    public List<Diplomatura> getDiplomaturasPendientes() {
        return planEstudios.getDiplomaturas().stream()
                .filter(d -> !cumpleRequisitosDiplomatura(d.getCodigo()))
                .toList();
    }

}

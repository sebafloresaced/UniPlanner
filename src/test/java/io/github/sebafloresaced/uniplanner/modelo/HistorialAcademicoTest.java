package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativasInsuficientesException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class HistorialAcademicoTest {
    private static final LocalDate PROMOCION = LocalDate.of(2026, 11, 20);
    private static final LocalDate PRIMER_FINAL = LocalDate.of(2026, 12, 10);
    private static final LocalDate SEGUNDO_FINAL = LocalDate.of(2026, 12, 20);
    private static final double DELTA = 1e-9;

    private PlanEstudios plan;
    private HistorialAcademico historial;

    @BeforeEach
    void setUp() {
        plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("A", "Materia A", 1, 1, 6));
        plan.agregarMateria(new Materia("B", "Materia B", 1, 2, 6));
        plan.agregarMateria(new Materia("C", "Materia C", 1, 2, 6));
        plan.agregarMateria(new Materia("D", "Materia D", 2, 1, 6));
        plan.agregarMateria(new Materia("E", "Materia E", 2, 2, 6));

        // B y C requieren A. D requiere ambas. E requiere D.
        plan.agregarCorrelativa("B", "A");
        plan.agregarCorrelativa("C", "A");
        plan.agregarCorrelativa("D", "B");
        plan.agregarCorrelativa("D", "C");
        plan.agregarCorrelativa("E", "D");
        plan.cerrarPlan();
        historial = new HistorialAcademico(plan);
    }

    private void regularizarMateria(String codigo) {
        historial.iniciarCursada(codigo);
        historial.regularizar(codigo);
    }

    private void promocionarMateria(String codigo, double nota) {
        historial.iniciarCursada(codigo);
        historial.promocionar(codigo, nota, PROMOCION);
    }

    private void prepararPromocionesEnCadena() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        promocionarMateria("C", 9);
        promocionarMateria("D", 7);
        promocionarMateria("E", 10);
    }

    private void prepararNotasConAplazos() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        regularizarMateria("C");
        historial.registrarFinal("B", 2, PRIMER_FINAL);
        historial.registrarFinal("C", 3, PRIMER_FINAL);
        historial.registrarFinal("B", 6, SEGUNDO_FINAL);
    }

    // El orden de iteración de un HashMap no está garantizado.
    private void verificarCodigos(List<Materia> materias, String... esperados) {
        Set<String> obtenidos = materias.stream()
                .map(Materia::getCodigo)
                .collect(Collectors.toSet());
        assertEquals(Set.of(esperados), obtenidos);
        assertEquals(esperados.length, materias.size(), "Hay materias repetidas");
    }

    // Inicialización
    @Test
    void crearHistorialCorrectamente() {
        assertEquals(0, historial.getCantidadMateriasAprobadas());
        assertEquals(0, historial.getCantidadFinalesPendientes());
        assertEquals(0, historial.getPorcentajeAvance(), DELTA);
    }

    @Test
    void rechazarPlanNulo() {
        assertThrows(NullPointerException.class, () -> new HistorialAcademico(null));
    }

    @Test
    void rechazarPlanAbierto() {
        PlanEstudios abierto = new PlanEstudios("Otro plan");
        abierto.agregarMateria(new Materia("X", "Materia X", 1, 1, 4));
        assertThrows(IllegalStateException.class, () -> new HistorialAcademico(abierto));
        assertFalse(abierto.estaCerrado());
    }

    @Test
    void inicializarTodasLasMateriasSinIniciar() {
        verificarCodigos(historial.getMateriasHabilitadas(), "A");
        verificarCodigos(historial.getFinalesHabilitados());
        verificarCodigos(historial.getPromocionesPendientes());
        assertEquals(0, historial.getCantidadMateriasAprobadas());
    }

    // Habilitación de cursadas
    @Test
    void permitirCursarMateriaSinCorrelativas() {
        assertTrue(historial.puedeCursar("A"));
    }

    @Test
    void impedirCursarConCorrelativasSinIniciar() {
        assertFalse(historial.puedeCursar("B"));
    }

    @Test
    void impedirCursarConCorrelativasEnCurso() {
        historial.iniciarCursada("A");
        assertFalse(historial.puedeCursar("B"));
    }

    @Test
    void permitirCursarConCorrelativasRegularizadas() {
        regularizarMateria("A");
        assertTrue(historial.puedeCursar("B"));
    }

    @Test
    void permitirCursarConCorrelativasAprobadas() {
        promocionarMateria("A", 8);
        assertTrue(historial.puedeCursar("B"));
    }

    @Test
    void permitirCursarConCorrelativasConPromocionPendiente() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        regularizarMateria("C");
        verificarCodigos(historial.getPromocionesPendientes(), "B");
        assertTrue(historial.puedeCursar("D"));
    }

    @Test
    void impedirCursarSiFaltaUnaCorrelativa() {
        regularizarMateria("A");
        regularizarMateria("B");
        assertFalse(historial.puedeCursar("D"));
    }

    // Habilitación de finales
    @Test
    void permitirRendirFinalConCorrelativasAprobadas() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        assertTrue(historial.puedeRendirFinal("B"));
    }

    @Test
    void impedirRendirFinalConCorrelativasRegularizadas() {
        regularizarMateria("A");
        regularizarMateria("B");
        assertFalse(historial.puedeRendirFinal("B"));
    }

    @Test
    void impedirRendirFinalSinRegularizar() {
        promocionarMateria("A", 8);
        assertFalse(historial.puedeRendirFinal("B"));
    }

    @Test
    void impedirRendirFinalConPromocionPendiente() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        assertFalse(historial.puedeRendirFinal("B"));
    }

    // Operaciones inválidas
    @Test
    void rechazarOperacionSobreMateriaInexistente() {
        assertThrows(MateriaNoEncontradaException.class, () -> historial.iniciarCursada("X"));
        verificarCodigos(historial.getMateriasHabilitadas(), "A");
    }

    @Test
    void rechazarInicioConCorrelativasInsuficientes() {
        assertThrows(CorrelativasInsuficientesException.class, () -> historial.iniciarCursada("B"));
        regularizarMateria("A");
        assertTrue(historial.puedeCursar("B"));
    }

    @Test
    void rechazarFinalConCorrelativasInsuficientes() {
        regularizarMateria("A");
        regularizarMateria("B");
        assertThrows(CorrelativasInsuficientesException.class, () -> historial.registrarFinal("B", 8, PRIMER_FINAL));
        assertEquals(0, historial.getCantidadMateriasAprobadas());
        assertEquals(2, historial.getCantidadFinalesPendientes());
    }

    @Test
    void rechazarSegundoInicioDeCursada() {
        historial.iniciarCursada("A");
        assertThrows(TransicionInvalidaException.class, () -> historial.iniciarCursada("A"));
        historial.regularizar("A");
        assertTrue(historial.puedeRendirFinal("A"));
    }

    // Propagación de promociones
    @Test
    void confirmarPromocionAlAprobarCorrelativa() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        verificarCodigos(historial.getPromocionesPendientes(), "B");
        historial.registrarFinal("A", 4, PRIMER_FINAL);
        verificarCodigos(historial.getPromocionesPendientes());
        assertEquals(2, historial.getCantidadMateriasAprobadas());
        assertEquals(6, historial.getPromedioSinAplazos(), DELTA);
    }

    @Test
    void confirmarPromocionesEnCadena() {
        prepararPromocionesEnCadena();
        verificarCodigos(historial.getPromocionesPendientes(), "B", "C", "D", "E");
        historial.registrarFinal("A", 4, PRIMER_FINAL);
        verificarCodigos(historial.getPromocionesPendientes());
        assertEquals(5, historial.getCantidadMateriasAprobadas());
        assertEquals(100, historial.getPorcentajeAvance(), DELTA);
        assertEquals(38.0 / 5, historial.getPromedioSinAplazos(), DELTA);
    }

    @Test
    void confirmarMultiplesPromocionesDependientes() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        promocionarMateria("C", 9);
        historial.registrarFinal("A", 4, PRIMER_FINAL);
        verificarCodigos(historial.getPromocionesPendientes());
        assertEquals(3, historial.getCantidadMateriasAprobadas());
        assertTrue(historial.puedeCursar("D"));
    }

    @Test
    void mantenerPromocionPendienteSiFaltaUnaCorrelativa() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        regularizarMateria("C");
        promocionarMateria("D", 7);
        historial.registrarFinal("B", 6, PRIMER_FINAL);
        verificarCodigos(historial.getPromocionesPendientes(), "D");
        assertEquals(2, historial.getCantidadMateriasAprobadas());
        historial.registrarFinal("C", 5, SEGUNDO_FINAL);
        verificarCodigos(historial.getPromocionesPendientes());
        assertEquals(4, historial.getCantidadMateriasAprobadas());
    }

    @Test
    void mantenerPromocionesPendientesAlDesaprobarFinal() {
        prepararPromocionesEnCadena();
        historial.registrarFinal("A", 3, PRIMER_FINAL);
        verificarCodigos(historial.getPromocionesPendientes(), "B", "C", "D", "E");
        assertEquals(0, historial.getCantidadMateriasAprobadas());
        assertTrue(historial.puedeRendirFinal("A"));
    }

    // Consultas
    @Test
    void obtenerMateriasHabilitadas() {
        regularizarMateria("A");
        verificarCodigos(historial.getMateriasHabilitadas(), "B", "C");
        historial.iniciarCursada("B");
        verificarCodigos(historial.getMateriasHabilitadas(), "C");
    }

    @Test
    void obtenerFinalesHabilitados() {
        regularizarMateria("A");
        regularizarMateria("B");
        regularizarMateria("C");
        verificarCodigos(historial.getFinalesHabilitados(), "A");
        historial.registrarFinal("A", 4, PRIMER_FINAL);
        verificarCodigos(historial.getFinalesHabilitados(), "B", "C");
    }

    @Test
    void obtenerPromocionesPendientes() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        regularizarMateria("C");
        verificarCodigos(historial.getPromocionesPendientes(), "B");
    }

    // Estadísticas
    @Test
    void calcularCantidadMateriasAprobadas() {
        prepararNotasConAplazos();
        assertEquals(2, historial.getCantidadMateriasAprobadas());
    }

    @Test
    void calcularCantidadFinalesPendientes() {
        regularizarMateria("A");
        regularizarMateria("B");
        assertEquals(2, historial.getCantidadFinalesPendientes());
        verificarCodigos(historial.getFinalesHabilitados(), "A");
    }

    @Test
    void calcularPorcentajeAvance() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        assertEquals(20, historial.getPorcentajeAvance(), DELTA);
        historial.registrarFinal("B", 7, PRIMER_FINAL);
        assertEquals(40, historial.getPorcentajeAvance(), DELTA);
    }

    @Test
    void calcularPromedioConAplazos() {
        prepararNotasConAplazos();
        assertEquals((8 + 2 + 3 + 6) / 4.0, historial.getPromedioConAplazos(), DELTA);
    }

    @Test
    void calcularPromedioSinAplazos() {
        prepararNotasConAplazos();
        assertEquals((8 + 6) / 2.0, historial.getPromedioSinAplazos(), DELTA);
    }

    @Test
    void calcularPromediosSinEvaluaciones() {
        assertEquals(0, historial.getPromedioConAplazos(), DELTA);
        assertEquals(0, historial.getPromedioSinAplazos(), DELTA);
    }

    @Test
    void excluirPromocionesPendientesDelPromedio() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        historial.registrarFinal("A", 2, PRIMER_FINAL);
        assertEquals(2, historial.getPromedioConAplazos(), DELTA);
        assertEquals(0, historial.getPromedioSinAplazos(), DELTA);
        historial.registrarFinal("A", 5, SEGUNDO_FINAL);
        assertEquals((2 + 5 + 8) / 3.0, historial.getPromedioConAplazos(), DELTA);
        assertEquals((5 + 8) / 2.0, historial.getPromedioSinAplazos(), DELTA);
    }

    @Test
    void desaprobarCursadaCorrectamente() {
        historial.iniciarCursada("A");
        historial.desaprobarCursada("A");
        assertAll(
                () -> assertTrue(historial.puedeCursar("A")),
                () -> assertFalse(historial.puedeRendirFinal("A")),
                () -> assertFalse(historial.puedeCursar("B")),
                () -> assertEquals(0, historial.getCantidadMateriasAprobadas())
        );
    }

    @Test
    void obtenerPlanEstudiosCorrectamente() {
        assertSame(plan, historial.getPlanEstudios());
    }

    // Validación cronológica de correlativas
    @Test
    void confirmarPromocionConFinalCargadoFueraDeOrden() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        historial.registrarFinal("A", 7, LocalDate.of(2026, 11, 10));
        assertAll(
                () -> assertEquals(2, historial.getCantidadMateriasAprobadas()),
                () -> assertTrue(historial.getPromocionesPendientes().isEmpty()),
                () -> assertEquals(7.5, historial.getPromedioSinAplazos(), DELTA)
        );
    }

    @Test
    void rechazarFinalAnteriorALaAprobacionDeCorrelativas() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        assertThrows(IllegalArgumentException.class,
                () -> historial.registrarFinal("B", 7, LocalDate.of(2026, 11, 10)));
        assertAll(
                () -> assertEquals(1, historial.getCantidadMateriasAprobadas()),
                () -> assertTrue(historial.puedeRendirFinal("B")),
                () -> assertEquals(8, historial.getPromedioConAplazos(), DELTA)
        );
    }

    @Test
    void rechazarAplazoAnteriorALaAprobacionDeCorrelativas() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        assertThrows(IllegalArgumentException.class,
                () -> historial.registrarFinal("B", 2, LocalDate.of(2026, 11, 10)));
        assertEquals(8, historial.getPromedioConAplazos(), DELTA);
    }

    @Test
    void permitirFinalEnMismaFechaDeAprobacionDeCorrelativa() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        historial.registrarFinal("B", 7, PROMOCION);
        assertEquals(2, historial.getCantidadMateriasAprobadas());
    }

    @Test
    void confirmarPromocionesEncadenadasConFechasDesordenadas() {
        prepararPromocionesEnCadena();
        historial.registrarFinal("A", 6, LocalDate.of(2026, 11, 10));
        assertAll(
                () -> assertEquals(5, historial.getCantidadMateriasAprobadas()),
                () -> assertTrue(historial.getPromocionesPendientes().isEmpty()),
                () -> assertEquals(100, historial.getPorcentajeAvance(), DELTA),
                () -> assertEquals(8, historial.getPromedioSinAplazos(), DELTA)
        );
    }

    @Test
    void considerarFechaDeLaUltimaCorrelativaAprobada() {
        promocionarMateria("A", 8);
        regularizarMateria("B");
        regularizarMateria("C");
        historial.registrarFinal("B", 7, PRIMER_FINAL);
        historial.registrarFinal("C", 9, SEGUNDO_FINAL);
        regularizarMateria("D");
        assertThrows(IllegalArgumentException.class,
                () -> historial.registrarFinal("D", 8, LocalDate.of(2026, 12, 15)));
        assertTrue(historial.puedeRendirFinal("D"));
    }

    @Test
    void conservarFechaPromocionSiCorrelativaSeAproboAntes() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        historial.registrarFinal("A", 7, LocalDate.of(2026, 11, 10));
        assertEquals(Optional.of(PROMOCION), historial.getFechaAprobacion("B"));
    }

    @Test
    void utilizarFechaCorrelativaSiSeAproboDespues() {
        regularizarMateria("A");
        promocionarMateria("B", 8);
        historial.registrarFinal("A", 7, PRIMER_FINAL);
        assertEquals(Optional.of(PRIMER_FINAL), historial.getFechaAprobacion("B"));
    }

    // Clonación
    @Test
    void clonCompartePlanEstudios() {
        HistorialAcademico clon = historial.clone();

        assertSame(historial.getPlanEstudios(), clon.getPlanEstudios());
    }

    @Test
    void clonTieneSituacionesIndependientes() {
        HistorialAcademico clon = historial.clone();

        clon.iniciarCursada("A");

        assertTrue(historial.puedeCursar("A"));
        assertFalse(clon.puedeCursar("A"));
    }

    @Test
    void clonTienePromocionesEncadenadasIndependientes() {
        prepararPromocionesEnCadena();
        HistorialAcademico clon = historial.clone();
        clon.registrarFinal("A", 8, PRIMER_FINAL);
        assertAll(
                () -> assertEquals(5, clon.getCantidadMateriasAprobadas()),
                () -> assertEquals(0, historial.getCantidadMateriasAprobadas()),
                () -> assertEquals(4, historial.getPromocionesPendientes().size())
        );
    }

    // Atomicidad
    @Test
    void conservarHistorialAlRegistrarFinalInvalido() {
        prepararPromocionesEnCadena();
        assertThrows(IllegalArgumentException.class,
                () -> historial.registrarFinal("A", 11, PRIMER_FINAL));
        assertAll(
                () -> assertEquals(0, historial.getCantidadMateriasAprobadas()),
                () -> assertEquals(4, historial.getPromocionesPendientes().size()),
                () -> assertTrue(historial.puedeRendirFinal("A")),
                () -> assertEquals(0, historial.getPromedioConAplazos(), DELTA)
        );
    }

    @Test
    void conservarHistorialAlPromocionarConNotaInvalida() {
        historial.iniciarCursada("A");
        assertThrows(IllegalArgumentException.class,
                () -> historial.promocionar("A", -1, PROMOCION));
        assertAll(
                () -> assertEquals(0, historial.getCantidadMateriasAprobadas()),
                () -> assertFalse(historial.puedeCursar("A")),
                () -> assertTrue(historial.getPromocionesPendientes().isEmpty())
        );
        assertDoesNotThrow(() -> historial.promocionar("A", 8, PROMOCION));
    }

    @Test
    void conservarHistorialAlRechazarSegundoFinalAprobado() {
        regularizarMateria("A");
        historial.registrarFinal("A", 7, PRIMER_FINAL);
        assertThrows(TransicionInvalidaException.class,
                () -> historial.registrarFinal("A", 9, SEGUNDO_FINAL));
        assertAll(
                () -> assertEquals(1, historial.getCantidadMateriasAprobadas()),
                () -> assertEquals(7, historial.getPromedioConAplazos(), DELTA),
                () -> assertEquals(Optional.of(PRIMER_FINAL), historial.getFechaAprobacion("A"))
        );
    }

}

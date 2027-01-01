package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.DiplomaturaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.DiplomaturaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DiplomaturaTest {
    private static final LocalDate FECHA = LocalDate.of(2025, 6, 10);
    private PlanEstudios plan;
    private Materia a;
    private Materia b;

    @BeforeEach
    void setUp() {
        plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("A", "Programación A", 1, 1, 8));
        plan.agregarMateria(new Materia("B", "Programación B", 1, 2, 4));
        plan.agregarMateria(new Materia("C", "Bases de datos", 2, 1, 6));
        plan.agregarCorrelativa("B", "A");
        a = plan.buscarMateria("A");
        b = plan.buscarMateria("B");
    }

    private void agregarDiplomaturaBase() {
        plan.agregarDiplomatura("D01", "Programación", "Nivel inicial", Set.of("A", "B"));
    }

    private HistorialAcademico crearHistorial() {
        agregarDiplomaturaBase();
        plan.cerrarPlan();
        return new HistorialAcademico(plan);
    }

    // Construcción e identidad
    @Test
    void crearDiplomaturaCorrectamente() {
        agregarDiplomaturaBase();
        Diplomatura d = plan.buscarDiplomatura("D01");
        assertAll(
                () -> assertEquals("D01", d.getCodigo()),
                () -> assertEquals("Programación", d.getNombre()),
                () -> assertEquals("Nivel inicial", d.getDescripcion()),
                () -> assertEquals(2, d.getCantidadMateriasRequeridas()),
                () -> assertEquals(Set.of(a, b), d.getMateriasRequeridas())
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rechazarCodigoInvalido(String codigo) {
        assertThrows(IllegalArgumentException.class,
                () -> new Diplomatura(codigo, "Programación", "Nivel inicial", Set.of(a)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rechazarNombreInvalido(String nombre) {
        assertThrows(IllegalArgumentException.class,
                () -> new Diplomatura("D01", nombre, "Nivel inicial", Set.of(a)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rechazarDescripcionInvalida(String descripcion) {
        assertThrows(IllegalArgumentException.class,
                () -> new Diplomatura("D01", "Programación", descripcion, Set.of(a)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rechazarRequisitosInvalidos(Set<Materia> materias) {
        assertThrows(IllegalArgumentException.class,
                () -> new Diplomatura("D01", "Programación", "Nivel inicial", materias));
    }

    @Test
    void compararPorContenidoDelCodigo() {
        Diplomatura original = new Diplomatura("D01", "Programación", "Inicial", Set.of(a));
        Diplomatura igual = new Diplomatura(new String("D01"), "Otra", "Avanzado", Set.of(b));
        Diplomatura distinta = new Diplomatura("D02", "Programación", "Inicial", Set.of(a));
        assertAll(
                () -> assertEquals(original, igual),
                () -> assertEquals(original.hashCode(), igual.hashCode()),
                () -> assertNotEquals(original, distinta),
                () -> assertNotEquals(original, "D01"),
                () -> assertFalse(original.equals(null))
        );
    }

    // Encapsulamiento
    @Test
    void copiarConjuntoDeEntrada() {
        Set<Materia> requisitos = new HashSet<>(Set.of(a));
        Diplomatura d = new Diplomatura("D01", "Programación", "Inicial", requisitos);
        requisitos.add(b);
        assertEquals(Set.of(a), d.getMateriasRequeridas());
    }

    @Test
    void impedirCambiosDesdeLasColeccionesDevueltas() {
        agregarDiplomaturaBase();
        Diplomatura d = plan.buscarDiplomatura("D01");
        assertThrows(UnsupportedOperationException.class, () -> d.getMateriasRequeridas().clear());
        assertThrows(UnsupportedOperationException.class, () -> plan.getDiplomaturas().clear());
        assertEquals(1, plan.getCantidadDiplomaturas());
        assertEquals(2, d.getCantidadMateriasRequeridas());
    }

    // Integración con el plan
    @Test
    void reutilizarLasInstanciasDelPlan() {
        agregarDiplomaturaBase();
        Diplomatura d = plan.buscarDiplomatura("D01");
        assertEquals(2, d.getCantidadMateriasRequeridas());
        for (Materia materia : d.getMateriasRequeridas()) {
            assertSame(plan.buscarMateria(materia.getCodigo()), materia);
        }
    }

    @Test
    void rechazarCodigoDuplicadoSinReemplazarLaOriginal() {
        agregarDiplomaturaBase();
        Diplomatura original = plan.buscarDiplomatura("D01");
        assertThrows(DiplomaturaDuplicadaException.class,
                () -> plan.agregarDiplomatura("D01", "Otra", "Otro nivel", Set.of("C")));
        assertSame(original, plan.buscarDiplomatura("D01"));
        assertEquals(1, plan.getCantidadDiplomaturas());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rechazarAltaSinCodigosDeMaterias(Set<String> codigos) {
        assertThrows(IllegalArgumentException.class,
                () -> plan.agregarDiplomatura("D01", "Programación", "Inicial", codigos));
        assertTrue(plan.getDiplomaturas().isEmpty());
    }

    @Test
    void rechazarMateriaInexistenteSinRegistrarUnaDiplomaturaParcial() {
        assertThrows(MateriaNoEncontradaException.class,
                () -> plan.agregarDiplomatura("D01", "Programación", "Inicial", Set.of("A", "X")));
        assertThrows(DiplomaturaNoEncontradaException.class, () -> plan.buscarDiplomatura("D01"));
        agregarDiplomaturaBase();
        assertEquals(1, plan.getCantidadDiplomaturas());
    }

    @Test
    void impedirAltasDespuesDelCierre() {
        plan.cerrarPlan();
        assertThrows(PlanCerradoException.class, this::agregarDiplomaturaBase);
        assertTrue(plan.getDiplomaturas().isEmpty());
    }

    // Avance académico
    @Test
    void comenzarSinAvance() {
        HistorialAcademico historial = crearHistorial();
        assertEquals(0.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        assertFalse(historial.cumpleRequisitosDiplomatura("D01"));
        assertEquals(Set.of(a, b), Set.copyOf(historial.getMateriasPendientesDiplomatura("D01")));
        assertTrue(historial.getDiplomaturasCompletadas().isEmpty());
        assertEquals(plan.getDiplomaturas(), historial.getDiplomaturasPendientes());
    }

    @Test
    void ignorarMateriasAjenasALaDiplomatura() {
        HistorialAcademico historial = crearHistorial();
        historial.iniciarCursada("C");
        historial.promocionar("C", 9, FECHA);
        assertEquals(0.0, historial.getPorcentajeAvanceDiplomatura("D01"));
    }

    @Test
    void calcularAvancePorCantidadDeMateriasAunqueTenganDistintosCreditos() {
        HistorialAcademico historial = crearHistorial();
        historial.iniciarCursada("A");
        historial.promocionar("A", 9, FECHA);
        assertEquals(50.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        assertEquals(List.of(b), historial.getMateriasPendientesDiplomatura("D01"));
        assertFalse(historial.cumpleRequisitosDiplomatura("D01"));
    }

    @Test
    void excluirRegularizadasYAplazosHastaAprobarElFinal() {
        HistorialAcademico historial = crearHistorial();
        historial.iniciarCursada("A");
        historial.regularizar("A");
        assertEquals(0.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        historial.registrarFinal("A", 3, FECHA);
        assertEquals(0.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        historial.registrarFinal("A", 4, FECHA.plusDays(15));
        assertEquals(50.0, historial.getPorcentajeAvanceDiplomatura("D01"));
    }

    @Test
    void completarDiplomaturaAlConfirmarseUnaPromocionPendiente() {
        HistorialAcademico historial = crearHistorial();
        historial.iniciarCursada("A");
        historial.regularizar("A");
        historial.iniciarCursada("B");
        historial.promocionar("B", 9, FECHA);

        assertEquals(List.of(b), historial.getPromocionesPendientes());
        assertEquals(0.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        assertFalse(historial.cumpleRequisitosDiplomatura("D01"));

        historial.registrarFinal("A", 7, FECHA.plusDays(10));

        assertTrue(historial.getPromocionesPendientes().isEmpty());
        assertTrue(historial.cumpleRequisitosDiplomatura("D01"));
        assertEquals(100.0, historial.getPorcentajeAvanceDiplomatura("D01"));
        assertTrue(historial.getMateriasPendientesDiplomatura("D01").isEmpty());
        assertEquals(plan.getDiplomaturas(), historial.getDiplomaturasCompletadas());
        assertTrue(historial.getDiplomaturasPendientes().isEmpty());
    }

    @Test
    void consultarDiplomaturaInexistente() {
        HistorialAcademico historial = crearHistorial();
        assertAll(
                () -> assertThrows(DiplomaturaNoEncontradaException.class,
                        () -> historial.cumpleRequisitosDiplomatura("X")),
                () -> assertThrows(DiplomaturaNoEncontradaException.class,
                        () -> historial.getPorcentajeAvanceDiplomatura("X")),
                () -> assertThrows(DiplomaturaNoEncontradaException.class,
                        () -> historial.getMateriasPendientesDiplomatura("X"))
        );
    }

    @Test
    void compartirRequisitosEntreDiplomaturasSinCompartirAvanceEntreEstudiantes() {
        agregarDiplomaturaBase();
        plan.agregarDiplomatura("D02", "Fundamentos", "Primer nivel", Set.of("A"));
        plan.cerrarPlan();
        Estudiante uno = new Estudiante("Ana", "Pérez", "12345", plan);
        Estudiante otro = new Estudiante("Luis", "Díaz", "12346", plan);
        uno.iniciarCursada("A");
        uno.promocionar("A", 9, FECHA);

        assertTrue(uno.cumpleRequisitosDiplomatura("D02"));
        assertEquals(List.of(plan.buscarDiplomatura("D02")), uno.getDiplomaturasCompletadas());
        assertEquals(List.of(plan.buscarDiplomatura("D01")), uno.getDiplomaturasPendientes());
        assertEquals(List.of(b), uno.getMateriasPendientesDiplomatura("D01"));
        assertEquals(50.0, uno.getPorcentajeAvanceDiplomatura("D01"));
        assertEquals(0.0, otro.getPorcentajeAvanceDiplomatura("D01"));
        assertFalse(otro.cumpleRequisitosDiplomatura("D02"));
        assertTrue(otro.getDiplomaturasCompletadas().isEmpty());
        assertEquals(2, otro.getDiplomaturasPendientes().size());
    }
}

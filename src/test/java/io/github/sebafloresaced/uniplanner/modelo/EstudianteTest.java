package io.github.sebafloresaced.uniplanner.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class EstudianteTest {
    private Estudiante estudiante;
    private PlanEstudios plan;

    @BeforeEach
    void setUp() {
        plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(
                new Materia("A", "Programación A", 1, 1, 6));
        plan.agregarMateria(
                new Materia("B", "Programación B", 1, 2, 6));
        plan.agregarCorrelativa("B", "A");
        plan.cerrarPlan();
        estudiante = new Estudiante("Sebastián", "Flores Acedo", "12345", plan);
    }

    // Creación
    @Test
    void crearEstudianteCorrectamente() {
        assertAll(
                () -> assertEquals("Sebastián", estudiante.getNombre()),
                () -> assertEquals("Flores Acedo", estudiante.getApellido()),
                () -> assertEquals("12345", estudiante.getLegajo()),
                () -> assertEquals(0, estudiante.getCantidadMateriasAprobadas())
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarNombreVacio(String nombre) {
        assertThrows(IllegalArgumentException.class, () -> new Estudiante(nombre, "Flores", "233", plan));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarApellidoVacio(String apellido) {
        assertThrows(IllegalArgumentException.class, () -> new Estudiante("Seba", apellido, "233", plan));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarLegajoVacio(String legajo) {
        assertThrows(IllegalArgumentException.class, () -> new Estudiante("Seba", "Flores", legajo, plan));
    }

    @Test
    void obtenerNombreCompleto() {
        assertEquals("Sebastián Flores Acedo", estudiante.getNombreCompleto());
    }

    // Igualdad
    @Test
    void estudiantesConMismoLegajoSonIguales() {
        Estudiante estudiante2 = new Estudiante("Seba", "Flores", "12345", plan);
        assertEquals(estudiante, estudiante2);
    }

    @Test
    void estudiantesConDistintoLegajoSonDiferentes() {
        Estudiante estudiante2 = new Estudiante("Seba", "Flores", "123", plan);
        assertNotEquals(estudiante, estudiante2);
    }

    @Test
    void estudiantesIgualesTienenMismoHashCode() {
        Estudiante estudiante2 = new Estudiante("Seba", "Flores", "12345", plan);
        assertEquals(estudiante.hashCode(), estudiante2.hashCode());
    }

    // Independencia de historiales
    @Test
    void estudiantesConMismoPlanTienenHistorialesIndependientes() {
        Estudiante estudiante2 = new Estudiante("Juan", "Pérez", "67890", plan);
        estudiante.iniciarCursada("A");
        estudiante.regularizar("A");

        assertAll(
                () -> assertFalse(estudiante.puedeCursar("A")),
                () -> assertTrue(estudiante.puedeCursar("B")),
                () -> assertTrue(estudiante2.puedeCursar("A")),
                () -> assertFalse(estudiante2.puedeCursar("B"))
        );
    }

    @Test
    void registrarFinalCorrectamente() {
        estudiante.iniciarCursada("A");
        estudiante.regularizar("A");

        assertTrue(estudiante.puedeRendirFinal("A"));

        estudiante.registrarFinal( "A", 8, LocalDate.of(2026, 12, 15));

        assertAll(
                () -> assertEquals(1, estudiante.getCantidadMateriasAprobadas()),
                () -> assertFalse(estudiante.puedeRendirFinal("A")),
                () -> assertEquals(50.0, estudiante.getPorcentajeAvance(), 0.001),
                () -> assertEquals(8.0, estudiante.getPromedioConAplazos(), 0.001)
        );
    }

    @Test
    void obtenerPlanEstudiosCorrectamente() {
        assertSame(plan, estudiante.getPlanEstudios());
    }

    @Test
    void obtenerRepresentacionTextual() {
        assertEquals("Sebastián Flores Acedo - Legajo: 12345",
                estudiante.toString());
    }

    @Test
    void estudianteEsIgualASiMismo() {
        assertTrue(estudiante.equals(estudiante));
    }

    @Test
    void estudianteEsDistintoDeNulo() {
        assertFalse(estudiante.equals(null));
    }

    @Test
    void estudianteEsDistintoDeOtroTipo() {
        assertFalse(estudiante.equals("12345"));
    }
}

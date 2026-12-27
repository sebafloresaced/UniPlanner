package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.MateriaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class PlanEstudiosTest {
    private PlanEstudios plan;
    private Materia materiaA;
    private Materia materiaB;
    private Materia materiaC;

    @BeforeEach
    void setUp() {
        plan = new PlanEstudios("Ingeniería Informática");
        materiaA = new Materia("A", "Programación A", 1, 1, 6);
        materiaB = new Materia("B", "Programación B", 1, 2, 6);
        materiaC = new Materia("C", "Programación C", 2, 1, 6);
    }

    private void cargarMaterias() {
        plan.agregarMateria(materiaA);
        plan.agregarMateria(materiaB);
        plan.agregarMateria(materiaC);
    }

    // Creación
    @Test
    void crearPlanCorrectamente() {
        assertAll(
                () -> assertEquals("Ingeniería Informática", plan.getNombre()),
                () -> assertEquals(0, plan.getCantidadMaterias()),
                () -> assertFalse(plan.estaCerrado())
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarNombreVacio(String nombre) {
        assertThrows(IllegalArgumentException.class, () -> new PlanEstudios(nombre));
    }

    // Gestión de materias
    @Test
    void agregarMateriaCorrectamente() {
        cargarMaterias();
        assertAll(
                () -> assertEquals(3, plan.getCantidadMaterias()),
                () -> assertEquals(materiaA, plan.buscarMateria("A")),
                () -> assertEquals(materiaB, plan.buscarMateria("B")),
                () -> assertEquals(materiaC, plan.buscarMateria("C"))
        );
    }

    @Test
    void rechazarMateriaDuplicada() {
        cargarMaterias();
        Materia duplicada = new Materia("A", "Otra materia", 3, 2, 8);
        assertThrows(MateriaDuplicadaException.class, () -> plan.agregarMateria(duplicada));
        assertEquals(3, plan.getCantidadMaterias());
    }

    @Test
    void rechazarMateriaNula() {
        assertThrows(NullPointerException.class, () -> plan.agregarMateria(null));
        assertEquals(0, plan.getCantidadMaterias());
    }

    @Test
    void buscarMateriaInexistente() {
        assertThrows(MateriaNoEncontradaException.class, () -> plan.buscarMateria("F"));
    }

    // Correlatividades
    @Test
    void agregarCorrelativaCorrectamente() {
        cargarMaterias();
        plan.agregarCorrelativa("A", "B");
        Materia a = plan.buscarMateria("A");
        Materia b = plan.buscarMateria("B");
        assertTrue(a.getCorrelativas().contains(b));
    }

    @Test
    void rechazarCorrelativaInexistente() {
        cargarMaterias();
        assertThrows(MateriaNoEncontradaException.class, () -> plan.agregarCorrelativa("A", "F"));
    }

    @Test
    void rechazarMateriaInexistenteAlAgregarCorrelativa() {
        cargarMaterias();
        assertThrows(MateriaNoEncontradaException.class, () -> plan.agregarCorrelativa("F", "A"));
    }

    // Clonación y encapsulamiento
    @Test
    void materiaAgregadaEsUnClon() {
        plan.agregarMateria(materiaA);
        Materia clon = plan.buscarMateria("A");
        assertAll(
                () -> assertNotSame(materiaA, clon),
                () -> assertEquals(materiaA, clon)
        );
    }

    @Test
    void planesConMateriasIndependientes() {
        PlanEstudios otroPlan = new PlanEstudios("Ingeniería Electrónica");
        cargarMaterias();
        otroPlan.agregarMateria(materiaA);
        otroPlan.agregarMateria(materiaB);
        plan.agregarCorrelativa("B", "A");
        assertAll(
                () -> assertNotSame(plan.buscarMateria("B"), otroPlan.buscarMateria("B")),
                () -> assertTrue(plan.buscarMateria("B").getCorrelativas().contains(plan.buscarMateria("A"))),
                () -> assertTrue(otroPlan.buscarMateria("B").getCorrelativas().isEmpty())
        );
    }

    @Test
    void protegerColeccionDeMaterias() {
        cargarMaterias();
        assertThrows(UnsupportedOperationException.class, () -> plan.getMaterias().clear());
        assertEquals(3, plan.getCantidadMaterias());
    }

    // Cierre del plan
    @Test
    void rechazarCierreDePlanVacio() {
        assertThrows(IllegalStateException.class, () -> plan.cerrarPlan());
        assertFalse(plan.estaCerrado());
    }

    @Test
    void cerrarPlanCorrectamente() {
        cargarMaterias();
        plan.cerrarPlan();
        assertAll(
                () -> assertTrue(plan.estaCerrado()),
                () -> assertEquals(3, plan.getCantidadMaterias()),
                () -> assertEquals(materiaA, plan.buscarMateria("A"))
        );
    }

    @Test
    void rechazarMateriaEnPlanCerrado() {
        cargarMaterias();
        plan.cerrarPlan();
        Materia materiaD = new Materia("D", "Programación D", 2, 2, 6);
        assertThrows(PlanCerradoException.class, () -> plan.agregarMateria(materiaD));
        assertEquals(3, plan.getCantidadMaterias());
    }

    @Test
    void rechazarCorrelativaEnPlanCerrado() {
        cargarMaterias();
        plan.cerrarPlan();
        assertThrows(PlanCerradoException.class, () -> plan.agregarCorrelativa("B", "A"));
        assertTrue(plan.buscarMateria("B").getCorrelativas().isEmpty());
    }
}

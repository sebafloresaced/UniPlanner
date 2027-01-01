package io.github.sebafloresaced.uniplanner.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OptativasTest {
    private Materia obligatoria;
    private Materia optativa;
    private PlanEstudios plan;

    @BeforeEach
    void setUp() {
        obligatoria = new Materia("A", "Programación", 1, 1, 6);
        optativa = crearOptativa("O1", 4);
        plan = new PlanEstudios("Ingeniería Informática", 12);
    }

    private Materia crearOptativa(String codigo, int horas) {
        return new Materia(codigo, "Optativa " + codigo, 5, 2, horas, TipoMateria.OPTATIVA);
    }

    // Materia
    @Test
    void constructorOriginalCreaMateriaObligatoria() {
        assertEquals(TipoMateria.OBLIGATORIA, obligatoria.getTipo());
        assertTrue(obligatoria.esObligatoria());
        assertFalse(obligatoria.esOptativa());
    }

    @Test
    void reconocerOptativaPorSuTipo() {
        assertEquals(TipoMateria.OPTATIVA, optativa.getTipo());
        assertTrue(optativa.esOptativa());
        assertFalse(optativa.esObligatoria());
    }

    @Test
    void rechazarTipoNulo() {
        assertThrows(NullPointerException.class,
                () -> new Materia("X", "Prueba", 1, 1, 4, null));
    }

    @Test
    void cadaHoraSemanalEquivaleAUnCredito() {
        assertEquals(6, obligatoria.getCreditos());
        assertEquals(4, optativa.getCreditos());
    }

    @Test
    void clonConservaTipoYCreditos() {
        Materia clon = optativa.clone();
        assertNotSame(optativa, clon);
        assertEquals(TipoMateria.OPTATIVA, clon.getTipo());
        assertEquals(4, clon.getCreditos());
    }

    @Test
    void igualdadSigueDependiendoSoloDelCodigo() {
        Materia otra = crearOptativa("A", 4);
        assertEquals(obligatoria, otra);
        assertEquals(obligatoria.hashCode(), otra.hashCode());
    }

    // PlanEstudios
    @Test
    void constructorOriginalNoExigeOptativas() {
        PlanEstudios original = new PlanEstudios("Plan anterior");
        original.agregarMateria(obligatoria);
        original.cerrarPlan();
        assertEquals(0, original.getCreditosOptativosRequeridos());
        assertEquals(6, original.getCreditosTotalesRequeridos());
    }

    @Test
    void rechazarRequisitoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new PlanEstudios("Plan", -1));
    }

    @Test
    void separarObligatoriasYOptativasSinDependerDelOrden() {
        Materia otra = crearOptativa("O2", 4);
        plan.agregarMateria(optativa);
        plan.agregarMateria(obligatoria);
        plan.agregarMateria(otra);
        assertEquals(Set.of(obligatoria), Set.copyOf(plan.getMateriasObligatorias()));
        assertEquals(Set.of(optativa, otra), Set.copyOf(plan.getMateriasOptativas()));
        assertEquals(3, plan.getCantidadMaterias());
    }

    @Test
    void ofrecerMasOptativasNoAumentaLosCreditosRequeridos() {
        plan.agregarMateria(obligatoria);
        for (int i = 1; i <= 4; i++) {
            plan.agregarMateria(crearOptativa("O" + i, 4));
        }
        plan.cerrarPlan();
        assertEquals(6, plan.getCreditosObligatorios());
        assertEquals(16, plan.getCreditosOptativosDisponibles());
        assertEquals(12, plan.getCreditosOptativosRequeridos());
        assertEquals(18, plan.getCreditosTotalesRequeridos());
    }

    @Test
    void creditosObligatoriosNoCompensanOptativasInsuficientes() {
        plan.agregarMateria(obligatoria);
        plan.agregarMateria(optativa);
        plan.agregarMateria(crearOptativa("O2", 4));
        assertThrows(IllegalStateException.class, plan::cerrarPlan);
        assertFalse(plan.estaCerrado());
    }

    @Test
    void permitirCorregirElPlanTrasUnCierreFallido() {
        plan.agregarMateria(obligatoria);
        plan.agregarMateria(optativa);
        plan.agregarMateria(crearOptativa("O2", 4));

        assertThrows(IllegalStateException.class, plan::cerrarPlan);
        assertFalse(plan.estaCerrado());

        // Comprobar que las materias anteriores no quedaron bloqueadas.
        plan.agregarCorrelativa("O1", "A");
        plan.agregarMateria(crearOptativa("O3", 4));
        plan.cerrarPlan();

        assertTrue(plan.estaCerrado());
        assertEquals(12, plan.getCreditosOptativosDisponibles());
        assertEquals(Set.of(obligatoria), plan.buscarMateria("O1").getCorrelativas());
    }

    @Test
    void sumarCreditosAunqueLasOptativasTenganCargasDistintas() {
        plan.agregarMateria(obligatoria);
        plan.agregarMateria(crearOptativa("O1", 5));
        plan.agregarMateria(crearOptativa("O2", 7));
        plan.cerrarPlan();
        assertEquals(12, plan.getCreditosOptativosDisponibles());
        assertTrue(plan.estaCerrado());
    }

    @Test
    void impedirCerrarPlanSinCreditosExigibles() {
        PlanEstudios sinRequisitos = new PlanEstudios("Sin requisitos", 0);
        sinRequisitos.agregarMateria(optativa);
        assertThrows(IllegalStateException.class, sinRequisitos::cerrarPlan);
        assertFalse(sinRequisitos.estaCerrado());
    }
}

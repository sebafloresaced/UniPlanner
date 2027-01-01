package io.github.sebafloresaced.uniplanner.persistencia.json;

import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlanInformatica2024Test {
    private PlanEstudios plan;

    @BeforeEach
    void cargarPlan() throws IOException {
        plan = new GestorPlanJSON().cargarPredeterminado("unmdp_informatica_2024");
    }

    @Test
    void cargarOfertaYCreditosRequeridos() {
        assertAll(
                () -> assertTrue(plan.estaCerrado()),
                () -> assertEquals(54, plan.getCantidadMaterias()),
                () -> assertEquals(40, plan.getMateriasObligatorias().size()),
                () -> assertEquals(14, plan.getMateriasOptativas().size()),
                () -> assertEquals(199, plan.getCreditosObligatorios()),
                () -> assertEquals(12, plan.getCreditosOptativosRequeridos()),
                () -> assertEquals(211, plan.getCreditosTotalesRequeridos()),
                () -> assertTrue(plan.getMateriasOptativas().stream()
                        .allMatch(m -> m.getCreditos() == 4))
        );
    }

    @Test
    void conservarCorrelativasDeVideojuegos() {
        var videojuegos = plan.buscarMateria("ING6320");
        assertTrue(videojuegos.esOptativa());
        assertEquals(Set.of(plan.buscarMateria("ING6205"), plan.buscarMateria("ING6306")),
                videojuegos.getCorrelativas());
    }

    @Test
    void conservarTrayectosDeDiplomaturas() {
        assertEquals(9, plan.getCantidadDiplomaturas());
        var web = plan.buscarDiplomatura("OCS1007-2025");
        assertEquals(Set.of(plan.buscarMateria("INGM105"), plan.buscarMateria("ING6301"),
                plan.buscarMateria("ING6102")), web.getMateriasRequeridas());
        var java = plan.buscarDiplomatura("OCS1014-2025");
        assertEquals(13, java.getCantidadMateriasRequeridas());
        assertTrue(java.getMateriasRequeridas().contains(plan.buscarMateria("ING6205")));
    }
}

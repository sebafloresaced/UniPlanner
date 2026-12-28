package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException;
import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaDuplicadaException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.dto.MateriaDTO;
import io.github.sebafloresaced.uniplanner.persistencia.dto.PlanEstudiosDTO;
import io.github.sebafloresaced.uniplanner.persistencia.mapper.PlanEstudiosMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlanEstudiosMapperTest {
    private PlanEstudios plan;

    @BeforeEach
    void setUp() {
        plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("C", "Programación C", 2, 1, 8));
        plan.agregarMateria(new Materia("B", "Programación B", 1, 2, 4));
        plan.agregarMateria(new Materia("A", "Programación A", 1, 1, 6));
        plan.agregarCorrelativa("C", "B");
        plan.agregarCorrelativa("C", "A");
        plan.agregarCorrelativa("B", "A");
        plan.cerrarPlan();
    }

    private MateriaDTO materia(String codigo, String... requisitos) {
        return new MateriaDTO(codigo, "Materia " + codigo, 1, 1, 6, List.of(requisitos));
    }

    private PlanEstudiosDTO dto(MateriaDTO... materias) {
        return new PlanEstudiosDTO("Plan de prueba", List.of(materias), true);
    }

    @Test
    void conservarPlanAbiertoAlConvertir() {
        PlanEstudios abierto = new PlanEstudios("Plan abierto");
        PlanEstudios recuperado = PlanEstudiosMapper.toModelo(PlanEstudiosMapper.toDTO(abierto));
        assertFalse(recuperado.estaCerrado());
    }

    @Test
    void permitirModificarPlanAbiertoRecuperado() {
        PlanEstudios abierto = new PlanEstudios("Plan abierto");
        PlanEstudios recuperado = PlanEstudiosMapper.toModelo(PlanEstudiosMapper.toDTO(abierto));
        recuperado.agregarMateria(new Materia("A", "Programación A", 1, 1, 6));
        assertEquals(1, recuperado.getCantidadMaterias());
    }

    @Test
    void permitirImportarPlanAbiertoVacio() {
        PlanEstudiosDTO dto = new PlanEstudiosDTO("Borrador", List.of(), false);
        PlanEstudios recuperado = PlanEstudiosMapper.toModelo(dto);
        assertAll(
                () -> assertFalse(recuperado.estaCerrado()),
                () -> assertEquals(0, recuperado.getCantidadMaterias())
        );
    }

    // Exportación
    @Test
    void exportarMateriasYCorrelativasOrdenadasPorCodigo() {
        PlanEstudiosDTO resultado = PlanEstudiosMapper.toDTO(plan);
        List<MateriaDTO> materias = resultado.getMaterias();

        assertEquals(plan.getNombre(), resultado.getNombre());
        assertEquals(List.of("A", "B", "C"), materias.stream().map(MateriaDTO::getCodigo).toList());
        assertTrue(materias.get(0).getCorrelativas().isEmpty());
        assertEquals(List.of("A"), materias.get(1).getCorrelativas());
        assertEquals(List.of("A", "B"), materias.get(2).getCorrelativas());
    }

    @Test
    void modificarDTOExportadoNoAlteraElPlan() {
        PlanEstudiosDTO resultado = PlanEstudiosMapper.toDTO(plan);
        resultado.getMaterias().get(2).setNombre("Otro nombre");
        resultado.getMaterias().get(2).setCorrelativas(List.of());
        resultado.setMaterias(List.of());

        assertEquals(3, plan.getCantidadMaterias());
        assertEquals("Programación C", plan.buscarMateria("C").getNombre());
        assertEquals(2, plan.buscarMateria("C").getCorrelativas().size());
    }

    // Importación
    @Test
    void importarCorrelativasAunqueAparezcanDespues() {
        PlanEstudiosDTO origen = dto(materia("C", "B"), materia("B", "A"), materia("A"));
        PlanEstudios resultado = PlanEstudiosMapper.toModelo(origen);

        Materia a = resultado.buscarMateria("A");
        Materia b = resultado.buscarMateria("B");
        Materia c = resultado.buscarMateria("C");
        assertTrue(resultado.estaCerrado());
        assertTrue(a.getCorrelativas().isEmpty());
        assertEquals(Set.of(a), b.getCorrelativas());
        assertEquals(Set.of(b), c.getCorrelativas());
        assertSame(b, c.getCorrelativas().iterator().next());
    }

    @Test
    void modificarDTOImportadoNoAlteraElModelo() {
        MateriaDTO origen = materia("A");
        PlanEstudios resultado = PlanEstudiosMapper.toModelo(dto(origen));
        origen.setCodigo("X");
        origen.setNombre("Cambio");

        assertEquals("A", resultado.buscarMateria("A").getCodigo());
        assertEquals("Materia A", resultado.buscarMateria("A").getNombre());
    }

    // Ida y vuelta
    @Test
    void conservarDatosYRelacionesEnUnaCopiaIndependiente() {
        PlanEstudios recuperado = PlanEstudiosMapper.toModelo(PlanEstudiosMapper.toDTO(plan));

        assertNotSame(plan, recuperado);
        assertEquals(plan.getNombre(), recuperado.getNombre());
        assertEquals(plan.getCantidadMaterias(), recuperado.getCantidadMaterias());
        assertTrue(recuperado.estaCerrado());

        for (Materia original : plan.getMaterias()) {
            Materia copia = recuperado.buscarMateria(original.getCodigo());
            assertNotSame(original, copia);
            assertEquals(original.getCodigo(), copia.getCodigo());
            assertEquals(original.getNombre(), copia.getNombre());
            assertEquals(original.getAnio(), copia.getAnio());
            assertEquals(original.getCuatrimestre(), copia.getCuatrimestre());
            assertEquals(original.getHorasSemanales(), copia.getHorasSemanales());
            assertEquals(original.getCorrelativas(), copia.getCorrelativas());
            for (Materia requisito : copia.getCorrelativas()) {
                assertSame(recuperado.buscarMateria(requisito.getCodigo()), requisito);
            }
        }
    }

    // Validaciones
    @Test
    void rechazarPlanNulo() {
        assertThrows(NullPointerException.class, () -> PlanEstudiosMapper.toDTO(null));
    }

    @Test
    void rechazarDTONulo() {
        assertThrows(NullPointerException.class, () -> PlanEstudiosMapper.toModelo(null));
    }

    @Test
    void rechazarPlanVacio() {
        assertThrows(IllegalStateException.class, () -> PlanEstudiosMapper.toModelo(dto()));
    }

    @Test
    void rechazarMateriaConAnioInvalido() {
        MateriaDTO invalida = materia("A");
        invalida.setAnio(0);
        assertThrows(IllegalArgumentException.class, () -> PlanEstudiosMapper.toModelo(dto(invalida)));
    }

    @Test
    void rechazarCodigosDuplicados() {
        PlanEstudiosDTO origen = dto(materia("A"), materia("A"));
        assertThrows(MateriaDuplicadaException.class, () -> PlanEstudiosMapper.toModelo(origen));
    }

    @Test
    void rechazarCorrelativaInexistente() {
        PlanEstudiosDTO origen = dto(materia("B", "A"));
        assertThrows(MateriaNoEncontradaException.class, () -> PlanEstudiosMapper.toModelo(origen));
    }

    @Test
    void rechazarCorrelativaDuplicada() {
        PlanEstudiosDTO origen = dto(materia("B", "A", "A"), materia("A"));
        assertThrows(CorrelativaDuplicadaException.class, () -> PlanEstudiosMapper.toModelo(origen));
    }

    @Test
    void rechazarCicloIndirecto() {
        PlanEstudiosDTO origen = dto(materia("A", "B"), materia("B", "C"), materia("C", "A"));
        assertThrows(CorrelativaCircularException.class, () -> PlanEstudiosMapper.toModelo(origen));
    }
}

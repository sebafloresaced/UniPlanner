package io.github.sebafloresaced.uniplanner.persistencia.json;

import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.modelo.Diplomatura;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlanCompletoJSONTest {
    private final GestorPlanJSON gestor = new GestorPlanJSON();

    @TempDir
    Path directorio;

    // B aparece primero para comprobar que las referencias se resuelven en otra pasada.
    private static final String COMPLETO = """
            {
              "nombre": "Ingeniería Informática",
              "cerrado": true,
              "creditosOptativosRequeridos": 4,
              "materias": [
                {"codigo":"B","nombre":"Videojuegos","anio":5,"cuatrimestre":2,
                 "horasSemanales":4,"tipo":"OPTATIVA","correlativas":["A"]},
                {"codigo":"A","nombre":"Programación A","anio":1,"cuatrimestre":2,
                 "horasSemanales":8,"tipo":"OBLIGATORIA","correlativas":[]}
              ],
              "diplomaturas": [
                {"codigo":"D01","nombre":"Programación","descripcion":"Nivel inicial",
                 "materiasRequeridas":["A","B"]}
              ]
            }
            """;

    private PlanEstudios cargar(String json) throws IOException {
        return gestor.importar(Files.writeString(directorio.resolve("entrada.json"), json));
    }

    private void verificarContenido(PlanEstudios plan) {
        Materia a = plan.buscarMateria("A");
        Materia b = plan.buscarMateria("B");
        Diplomatura d = plan.buscarDiplomatura("D01");
        assertAll(
                () -> assertEquals("Ingeniería Informática", plan.getNombre()),
                () -> assertEquals(2, plan.getCantidadMaterias()),
                () -> assertEquals(4, plan.getCreditosOptativosRequeridos()),
                () -> assertTrue(a.esObligatoria()),
                () -> assertTrue(b.esOptativa()),
                () -> assertEquals(4, b.getCreditos()),
                () -> assertEquals(Set.of(a), b.getCorrelativas()),
                () -> assertEquals(1, plan.getCantidadDiplomaturas()),
                () -> assertEquals("Programación", d.getNombre()),
                () -> assertEquals("Nivel inicial", d.getDescripcion()),
                () -> assertEquals(Set.of(a, b), d.getMateriasRequeridas())
        );
        for (Materia requerida : d.getMateriasRequeridas()) {
            assertSame(plan.buscarMateria(requerida.getCodigo()), requerida);
        }
    }

    @Test
    void importarPlanConReferenciasEnCualquierOrden() throws IOException {
        PlanEstudios plan = cargar(COMPLETO);
        assertTrue(plan.estaCerrado());
        verificarContenido(plan);
    }

    @Test
    void conservarDatosAlExportarYVolverAImportar() throws IOException {
        PlanEstudios original = cargar(COMPLETO);
        Path archivo = directorio.resolve("salida.json");
        gestor.exportar(original, archivo);
        PlanEstudios copia = gestor.importar(archivo);
        assertTrue(copia.estaCerrado());
        verificarContenido(copia);
        assertNotSame(original.buscarMateria("A"), copia.buscarMateria("A"));
    }

    @Test
    void conservarPlanAbierto() throws IOException {
        PlanEstudios plan = cargar(COMPLETO.replace("\"cerrado\": true", "\"cerrado\": false"));
        Path archivo = directorio.resolve("abierto.json");
        gestor.exportar(plan, archivo);
        PlanEstudios copia = gestor.importar(archivo);
        assertFalse(copia.estaCerrado());
        verificarContenido(copia);
    }

    @Test
    void leerFormatoAnterior() throws IOException {
        PlanEstudios plan = cargar("""
                {"nombre":"Anterior","cerrado":true,"materias":[
                  {"codigo":"A","nombre":"Programación","anio":1,"cuatrimestre":1,
                   "horasSemanales":6,"correlativas":[]}
                ]}
                """);
        assertEquals(0, plan.getCreditosOptativosRequeridos());
        assertTrue(plan.buscarMateria("A").esObligatoria());
        assertTrue(plan.getDiplomaturas().isEmpty());
    }

    @Test
    void rechazarRequisitoInexistente() {
        String json = COMPLETO.replace("[\"A\",\"B\"]", "[\"A\",\"X\"]");
        assertThrows(MateriaNoEncontradaException.class, () -> cargar(json));
    }

    @Test
    void rechazarRequisitoDuplicado() {
        String json = COMPLETO.replace("[\"A\",\"B\"]", "[\"A\",\"A\"]");
        assertThrows(IllegalArgumentException.class, () -> cargar(json));
    }
}

package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.FormatoPlanInvalidoException;
import io.github.sebafloresaced.uniplanner.excepciones.MateriaNoEncontradaException;
import io.github.sebafloresaced.uniplanner.excepciones.PlanCerradoException;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.json.GestorPlanJSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.JacksonException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class GestorPlanJSONTest {
    @TempDir
    Path directorio;

    private GestorPlanJSON gestor;
    private Path archivo;
    private PlanEstudios plan;

    @BeforeEach
    void setUp() {
        gestor = new GestorPlanJSON();
        archivo = directorio.resolve("plan.json");
        plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("A", "Programación A", 1, 1, 6));
        plan.agregarMateria(new Materia("B", "Programación B", 1, 2, 4));
        plan.agregarCorrelativa("B", "A");
    }

    @Test
    void exportarCreaArchivoConContenido() throws IOException {
        gestor.exportar(plan, archivo);

        assertTrue(Files.isRegularFile(archivo));
        assertFalse(Files.readString(archivo).isBlank());
    }

    @Test
    void recuperarPlanCerradoConMateriasYCorrelativas() throws IOException {
        plan.cerrarPlan();
        gestor.exportar(plan, archivo);

        PlanEstudios recuperado = gestor.importar(archivo);
        Materia b = recuperado.buscarMateria("B");

        assertAll(
                () -> assertTrue(recuperado.estaCerrado()),
                () -> assertEquals("Ingeniería Informática", recuperado.getNombre()),
                () -> assertEquals(2, recuperado.getCantidadMaterias()),
                () -> assertEquals("Programación B", b.getNombre()),
                () -> assertEquals(1, b.getAnio()),
                () -> assertEquals(2, b.getCuatrimestre()),
                () -> assertEquals(4, b.getHorasSemanales()),
                () -> assertEquals(Set.of(recuperado.buscarMateria("A")), b.getCorrelativas())
        );
        assertThrows(PlanCerradoException.class,
                () -> recuperado.agregarMateria(new Materia("C", "Programación C", 2, 1, 6)));
    }

    @Test
    void guardarBorradorContinuarEditandoYCerrar() throws IOException {
        gestor.exportar(plan, archivo);
        PlanEstudios borrador = gestor.importar(archivo);
        assertFalse(borrador.estaCerrado());

        borrador.agregarMateria(new Materia("C", "Programación C", 2, 1, 6));
        borrador.agregarCorrelativa("C", "B");
        borrador.cerrarPlan();
        gestor.exportar(borrador, archivo);

        PlanEstudios definitivo = gestor.importar(archivo);
        assertTrue(definitivo.estaCerrado());
        assertEquals(3, definitivo.getCantidadMaterias());
        assertEquals(Set.of(definitivo.buscarMateria("B")), definitivo.buscarMateria("C").getCorrelativas());
        assertEquals(2, plan.getCantidadMaterias());
    }

    @Test
    void conservarBorradorVacio() throws IOException {
        gestor.exportar(new PlanEstudios("Borrador"), archivo);
        PlanEstudios recuperado = gestor.importar(archivo);
        assertFalse(recuperado.estaCerrado());
        assertEquals(0, recuperado.getCantidadMaterias());
    }

    @Test
    void importarArchivoExternoConMateriasEnOrdenInverso() throws IOException {
        Files.writeString(archivo, """
                {
                  "nombre": "Plan externo",
                  "cerrado": true,
                  "materias": [
                    {"codigo":"B","nombre":"Álgebra II","anio":1,"cuatrimestre":2,
                     "horasSemanales":4,"correlativas":["A"]},
                    {"codigo":"A","nombre":"Álgebra I","anio":1,"cuatrimestre":1,
                     "horasSemanales":6,"correlativas":[]}
                  ]
                }
                """);

        PlanEstudios recuperado = gestor.importar(archivo);
        assertTrue(recuperado.estaCerrado());
        assertEquals("Álgebra I", recuperado.buscarMateria("A").getNombre());
        assertEquals(Set.of(recuperado.buscarMateria("A")),
                recuperado.buscarMateria("B").getCorrelativas());
    }

    @Test
    void importarComoBorradorSiSeOmiteCerrado() throws IOException {
        Files.writeString(archivo, """
                {"nombre":"Plan externo","materias":[]}
                """);

        assertFalse(gestor.importar(archivo).estaCerrado());
    }

    @Test
    void rechazarPlanCerradoVacio() throws IOException {
        Files.writeString(archivo, """
                {"nombre":"Plan inválido","cerrado":true,"materias":[]}
                """);

        assertThrows(IllegalStateException.class, () -> gestor.importar(archivo));
    }

    @Test
    void rechazarCorrelativaInexistente() throws IOException {
        Files.writeString(archivo, """
                {
                  "nombre":"Plan incompleto",
                  "cerrado":false,
                  "materias":[
                    {"codigo":"B","nombre":"Álgebra II","anio":1,"cuatrimestre":2,
                     "horasSemanales":4,"correlativas":["A"]}
                  ]
                }
                """);

        assertThrows(MateriaNoEncontradaException.class, () -> gestor.importar(archivo));
    }

    @Test
    void rechazarArchivoInexistente() {
        assertThrows(NoSuchFileException.class, () -> gestor.importar(archivo));
    }

    @Test
    void rechazarJsonIncompleto() throws IOException {
        Files.writeString(archivo, "{");
        FormatoPlanInvalidoException excepcion = assertThrows(
                FormatoPlanInvalidoException.class,
                () -> gestor.importar(archivo));
        assertInstanceOf(JacksonException.class, excepcion.getCause());
    }

    @Test
    void rechazarPropiedadDesconocida() throws IOException {
        Files.writeString(archivo, """
            {"nombre":"Plan","cerrado":false,
             "materias":[],"campoExtra":1}
            """);

        assertThrows(FormatoPlanInvalidoException.class,
                () -> gestor.importar(archivo));
    }

    @Test
    void rechazarContenidoJsonNulo() throws IOException {
        Files.writeString(archivo, "null");
        assertThrows(FormatoPlanInvalidoException.class,
                () -> gestor.importar(archivo));
    }

    @Test
    void rechazarPlanNuloSinCrearArchivo() {
        assertThrows(NullPointerException.class, () -> gestor.exportar(null, archivo));
        assertFalse(Files.exists(archivo));
    }

    @Test
    void rechazarRutaNulaAlExportar() {
        assertThrows(NullPointerException.class, () -> gestor.exportar(plan, null));
    }

    @Test
    void rechazarRutaNulaAlImportar() {
        assertThrows(NullPointerException.class, () -> gestor.importar(null));
    }

    @Test
    void reemplazarArchivoExistente() throws IOException {
        gestor.exportar(plan, archivo);
        PlanEstudios nuevo = new PlanEstudios("Nuevo plan");
        gestor.exportar(nuevo, archivo);
        PlanEstudios recuperado = gestor.importar(archivo);
        assertEquals("Nuevo plan", recuperado.getNombre());
        assertEquals(0, recuperado.getCantidadMaterias());
    }

    @Test
    void noDejarArchivosTemporales() throws IOException {
        gestor.exportar(plan, archivo);
        try (Stream<Path> archivos = Files.list(directorio)) {
            assertEquals(1, archivos.count());
        }
    }

    @Test
    void eliminarTemporalSiFallaElMovimiento() throws IOException {
        Path destino = Files.createDirectory(directorio.resolve("destino"));
        Files.writeString(destino.resolve("original.txt"), "Contenido");
        assertThrows(IOException.class,
                () -> gestor.exportar(plan, destino));
        assertEquals("Contenido",
                Files.readString(destino.resolve("original.txt")));
        try (Stream<Path> archivos = Files.list(directorio)) {
            assertEquals(1, archivos.count());
        }
    }

    // Planes predeterminados
    @Test
    void cargarPlanPredeterminado() throws IOException {
        PlanEstudios plan = gestor.cargarPredeterminado("ejemplo");
        assertAll(
                () -> assertEquals("Plan de ejemplo", plan.getNombre()),
                () -> assertEquals(3, plan.getCantidadMaterias()),
                () -> assertTrue(plan.estaCerrado())
        );
    }

    @Test
    void conservarCorrelativasDePlanPredeterminado() throws IOException {
        PlanEstudios plan = gestor.cargarPredeterminado("ejemplo");

        Materia a = plan.buscarMateria("A");
        Materia b = plan.buscarMateria("B");
        Materia c = plan.buscarMateria("C");

        assertAll(
                () -> assertTrue(a.getCorrelativas().isEmpty()),
                () -> assertEquals(Set.of(a), b.getCorrelativas()),
                () -> assertEquals(Set.of(b), c.getCorrelativas())
        );
    }

    @Test
    void rechazarPlanPredeterminadoInexistente() {
        assertThrows(FileNotFoundException.class,
                () -> gestor.cargarPredeterminado("inexistente"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "../archivo", "plan.json", "a/b"})
    void rechazarIdentificadorInvalido(String nombre) {
        assertThrows(IllegalArgumentException.class,
                () -> gestor.cargarPredeterminado(nombre));
    }

    @Test
    void cargarPlanesPredeterminadosIndependientes() throws IOException {
        PlanEstudios primero = gestor.cargarPredeterminado("ejemplo");
        PlanEstudios segundo = gestor.cargarPredeterminado("ejemplo");

        assertNotSame(primero, segundo);
        assertNotSame(
                primero.buscarMateria("A"),
                segundo.buscarMateria("A"));
    }
}

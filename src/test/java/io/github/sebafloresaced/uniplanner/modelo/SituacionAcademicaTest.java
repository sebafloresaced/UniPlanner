package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroPromocion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SituacionAcademicaTest {
    private SituacionAcademica situacion;
    private LocalDate fechaPromocion;
    private LocalDate fechaPrimerFinal;
    private LocalDate fechaSegundoFinal;

    @BeforeEach
    void setUp() {
        situacion = new SituacionAcademica();
        fechaPromocion = LocalDate.of(2026, 11, 20);
        fechaPrimerFinal = LocalDate.of(2026, 12, 10);
        fechaSegundoFinal = LocalDate.of(2026, 12, 20);
    }

    // Métodos auxiliares
    private void prepararMateriaEnCurso() {
        situacion.iniciarCursada();
    }

    private void prepararMateriaRegularizada() {
        prepararMateriaEnCurso();
        situacion.regularizar();
    }

    private void prepararMateriaPromocionada() {
        prepararMateriaEnCurso();
        situacion.promocionar(8, fechaPromocion, true);
    }

    private void prepararPromocionPendiente() {
        prepararMateriaEnCurso();
        situacion.promocionar(8, fechaPromocion, false);
    }

    private void prepararMateriaAprobadaPorFinal() {
        prepararMateriaRegularizada();
        situacion.registrarFinal(7, fechaPrimerFinal);
    }

    // Estado inicial
    @Test
    void situacionInicialSinIniciar() {
        assertAll(
                () -> assertFalse(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertFalse(situacion.tienePromocionPendiente()),
                () -> assertFalse(situacion.estaPromocionada()),
                () -> assertTrue(situacion.permiteIniciarCursada()),
                () -> assertFalse(situacion.permiteRendirFinal())
        );
    }

    @Test
    void situacionInicialSinEvaluaciones() {
        assertAll(
                () -> assertEquals(0, situacion.getCantidadFinalesRendidos()),
                () -> assertEquals(0, situacion.getCantidadAplazos()),
                () -> assertTrue(situacion.getFinales().isEmpty()),
                () -> assertTrue(situacion.getEvaluacionAprobada().isEmpty())
        );
    }

    // Cursada
    @Test
    void iniciarCursadaCorrectamente() {
        situacion.iniciarCursada();
        assertAll(
                () -> assertFalse(situacion.permiteIniciarCursada()),
                () -> assertFalse(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertFalse(situacion.permiteRendirFinal())
        );
    }

    @Test
    void rechazarInicioDeCursadaYaIniciada() {
        prepararMateriaEnCurso();
        assertThrows(TransicionInvalidaException.class, () -> situacion.iniciarCursada());
    }

    @Test
    void desaprobarCursadaCorrectamente() {
        prepararMateriaEnCurso();
        situacion.desaprobarCursada();
        assertAll(
                () -> assertTrue(situacion.permiteIniciarCursada()),
                () -> assertFalse(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada())
        );
    }

    @Test
    void permitirRecursarLuegoDeDesaprobar() {
        prepararMateriaEnCurso();
        situacion.desaprobarCursada();
        assertDoesNotThrow(() -> situacion.iniciarCursada());
        assertFalse(situacion.permiteIniciarCursada());
    }

    @Test
    void regularizarCorrectamente() {
        prepararMateriaRegularizada();
        assertAll(
                () -> assertTrue(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.permiteRendirFinal()),
                () -> assertFalse(situacion.permiteIniciarCursada())
        );
    }

    @Test
    void rechazarRegularizacionSinCursar() {
        assertThrows(TransicionInvalidaException.class, () -> situacion.regularizar());
        assertFalse(situacion.tieneCursadaAprobada());
    }

    // Promoción
    @Test
    void promocionarConCorrelativasAprobadas() {
        prepararMateriaPromocionada();
        assertAll(
                () -> assertTrue(situacion.tieneCursadaAprobada()),
                () -> assertTrue(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.estaPromocionada()),
                () -> assertFalse(situacion.tienePromocionPendiente()),
                () -> assertFalse(situacion.permiteRendirFinal())
        );
    }

    @Test
    void promocionarConCorrelativasPendientes() {
        prepararPromocionPendiente();
        assertAll(
                () -> assertTrue(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.tienePromocionPendiente()),
                () -> assertFalse(situacion.estaPromocionada()),
                () -> assertFalse(situacion.permiteRendirFinal()),
                () -> assertTrue(situacion.getEvaluacionAprobada().isEmpty())
        );
    }

    @Test
    void rechazarPromocionSinCursar() {
        assertThrows(TransicionInvalidaException.class,
                () -> situacion.promocionar(8, fechaPromocion, true));
        assertFalse(situacion.tieneMateriaAprobada());
    }

    @Test
    void confirmarPromocionPendiente() {
        prepararPromocionPendiente();
        situacion.confirmarPromocion(fechaPrimerFinal);
        assertAll(
                () -> assertTrue(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.estaPromocionada()),
                () -> assertFalse(situacion.tienePromocionPendiente())
        );
    }

    @Test
    void rechazarConfirmacionSinPromocionPendiente() {
        assertThrows(TransicionInvalidaException.class, () -> situacion.confirmarPromocion(fechaPrimerFinal));
    }

    @Test
    void conservarNotaAlConfirmarPromocion() {
        prepararPromocionPendiente();
        situacion.confirmarPromocion(fechaPrimerFinal);
        assertEquals(8, situacion.getEvaluacionAprobada().orElseThrow().getNota());
    }

    // Finales
    @Test
    void aprobarFinalCorrectamente() {
        prepararMateriaAprobadaPorFinal();
        assertAll(
                () -> assertTrue(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.estaPromocionada()),
                () -> assertFalse(situacion.permiteRendirFinal()),
                () -> assertEquals(1, situacion.getCantidadFinalesRendidos())
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {1, 2, 3, 3.99})
    void desaprobarFinalConservaRegularidad(double nota) {
        prepararMateriaRegularizada();
        situacion.registrarFinal(nota, fechaPrimerFinal);
        assertAll(
                () -> assertTrue(situacion.tieneCursadaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.permiteRendirFinal()),
                () -> assertEquals(1, situacion.getCantidadAplazos())
        );
    }

    @Test
    void rechazarFinalSinRegularizar() {
        assertThrows(TransicionInvalidaException.class, () -> situacion.registrarFinal(7, fechaPrimerFinal));
        assertTrue(situacion.getFinales().isEmpty());
    }

    @Test
    void rechazarFinalDeMateriaAprobada() {
        prepararMateriaAprobadaPorFinal();
        assertThrows(TransicionInvalidaException.class, () -> situacion.registrarFinal(8, fechaSegundoFinal));
        assertEquals(1, situacion.getCantidadFinalesRendidos());
    }

    @Test
    void rechazarFinalConPromocionPendiente() {
        prepararPromocionPendiente();
        assertThrows(TransicionInvalidaException.class, () -> situacion.registrarFinal(7, fechaPrimerFinal));
        assertTrue(situacion.getFinales().isEmpty());
    }

    // Estadísticas y registros
    @Test
    void calcularCantidadFinalesRendidos() {
        prepararMateriaRegularizada();
        situacion.registrarFinal(2, fechaPrimerFinal);
        situacion.registrarFinal(7, fechaSegundoFinal);
        assertEquals(2, situacion.getCantidadFinalesRendidos());
    }

    @Test
    void calcularCantidadAplazos() {
        prepararMateriaRegularizada();
        situacion.registrarFinal(2, fechaPrimerFinal);
        situacion.registrarFinal(3, fechaSegundoFinal);
        situacion.registrarFinal(8, fechaSegundoFinal.plusDays(10));
        assertAll(
                () -> assertEquals(2, situacion.getCantidadAplazos()),
                () -> assertEquals(3, situacion.getCantidadFinalesRendidos()),
                () -> assertTrue(situacion.tieneMateriaAprobada())
        );
    }

    @Test
    void obtenerEvaluacionAprobadaPorFinal() {
        prepararMateriaAprobadaPorFinal();
        RegistroFinal registro = assertInstanceOf(
                RegistroFinal.class,
                situacion.getEvaluacionAprobada().orElseThrow()
        );
        assertAll(
                () -> assertEquals(7, registro.getNota()),
                () -> assertEquals(fechaPrimerFinal, registro.getFecha())
        );
    }

    @Test
    void obtenerEvaluacionAprobadaPorPromocion() {
        prepararMateriaPromocionada();
        RegistroPromocion registro = assertInstanceOf(
                RegistroPromocion.class,
                situacion.getEvaluacionAprobada().orElseThrow()
        );
        assertAll(
                () -> assertEquals(8, registro.getNota()),
                () -> assertEquals(fechaPromocion, registro.getFecha())
        );
    }

    @Test
    void protegerColeccionDeFinales() {
        prepararMateriaAprobadaPorFinal();
        assertThrows(UnsupportedOperationException.class, () -> situacion.getFinales().clear());
        assertEquals(1, situacion.getCantidadFinalesRendidos());
    }
}
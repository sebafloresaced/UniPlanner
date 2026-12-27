package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;
import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroPromocion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Optional;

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
        situacion.promocionar(8, fechaPromocion, Optional.of(fechaPromocion));
    }

    private void prepararPromocionPendiente() {
        prepararMateriaEnCurso();
        situacion.promocionar(8, fechaPromocion, Optional.empty());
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
                () -> situacion.promocionar(8, fechaPromocion, Optional.of(fechaPromocion)));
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

    // Fechas de aprobación y promoción
    @Test
    void materiaSinIniciarNoTieneFechaAprobacion() {
        assertTrue(situacion.getFechaAprobacion().isEmpty());
    }

    @Test
    void materiaSinPromocionarNoTieneFechaPromocion() {
        assertTrue(situacion.getFechaPromocion().isEmpty());
    }

    @Test
    void obtenerFechaAprobacionPorFinal() {
        LocalDate fecha = LocalDate.of(2026, 12, 10);
        situacion.iniciarCursada();
        situacion.regularizar();
        situacion.registrarFinal(7, fecha);
        assertEquals(Optional.of(fecha), situacion.getFechaAprobacion());
    }

    @Test
    void obtenerFechaDePromocionPendiente() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        situacion.iniciarCursada();
        situacion.promocionar(8, fecha, Optional.empty());
        assertAll(
                () -> assertEquals(Optional.of(fecha), situacion.getFechaPromocion()),
                () -> assertTrue(situacion.getFechaAprobacion().isEmpty())
        );
    }

    @Test
    void obtenerFechasDePromocionConfirmada() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        LocalDate confirmacion = LocalDate.of(2026, 12, 10);
        situacion.iniciarCursada();
        situacion.promocionar(8, fecha, Optional.of(confirmacion));
        assertAll(
                () -> assertEquals(Optional.of(fecha), situacion.getFechaPromocion()),
                () -> assertEquals(Optional.of(confirmacion), situacion.getFechaAprobacion())
        );
    }

    // Validación cronológica
    @Test
    void permitirAplazosFueraDeOrdenCronologico() {
        situacion.iniciarCursada();
        situacion.regularizar();
        situacion.registrarFinal(2, LocalDate.of(2026, 12, 20));
        situacion.registrarFinal(3, LocalDate.of(2026, 12, 10));
        assertAll(
                () -> assertEquals(2, situacion.getCantidadAplazos()),
                () -> assertEquals(2, situacion.getCantidadFinalesRendidos()),
                () -> assertFalse(situacion.tieneMateriaAprobada())
        );
    }

    @Test
    void rechazarAprobacionAnteriorAUnAplazo() {
        situacion.iniciarCursada();
        situacion.regularizar();
        situacion.registrarFinal(2, LocalDate.of(2026, 12, 20));
        assertThrows(IllegalArgumentException.class,
                () -> situacion.registrarFinal(8, LocalDate.of(2026, 12, 10)));
        assertAll(
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.permiteRendirFinal()),
                () -> assertEquals(1, situacion.getCantidadFinalesRendidos()),
                () -> assertTrue(situacion.getFechaAprobacion().isEmpty())
        );
    }

    @Test
    void rechazarAprobacionAnteriorACualquierAplazo() {
        situacion.iniciarCursada();
        situacion.regularizar();
        situacion.registrarFinal(2, LocalDate.of(2026, 12, 20));
        situacion.registrarFinal(3, LocalDate.of(2026, 12, 5));
        assertThrows(IllegalArgumentException.class,
                () -> situacion.registrarFinal(7, LocalDate.of(2026, 12, 10)));
        assertEquals(2, situacion.getCantidadFinalesRendidos());
    }

    @Test
    void permitirAprobacionPosteriorATodosLosAplazos() {
        situacion.iniciarCursada();
        situacion.regularizar();
        situacion.registrarFinal(2, LocalDate.of(2026, 12, 15));
        situacion.registrarFinal(3, LocalDate.of(2026, 12, 5));
        situacion.registrarFinal(8, LocalDate.of(2026, 12, 20));
        assertAll(
                () -> assertTrue(situacion.tieneMateriaAprobada()),
                () -> assertEquals(3, situacion.getCantidadFinalesRendidos()),
                () -> assertEquals(2, situacion.getCantidadAplazos())
        );
    }

    @Test
    void rechazarConfirmacionAnteriorALaPromocionSinModificarEstado() {
        situacion.iniciarCursada();
        assertThrows(IllegalArgumentException.class,
                () -> situacion.promocionar(
                        8,
                        LocalDate.of(2026, 11, 20),
                        Optional.of(LocalDate.of(2026, 11, 10))
                ));
        assertAll(
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertFalse(situacion.tienePromocionPendiente()),
                () -> assertTrue(situacion.getFechaPromocion().isEmpty())
        );
    }

    // Clonación
    @Test
    void clonEsInstanciaDiferente() {
        SituacionAcademica clon = situacion.clone();

        assertNotSame(situacion, clon);
    }

    @Test
    void clonTienePromocionIndependiente() {
        prepararPromocionPendiente();

        SituacionAcademica clon = situacion.clone();

        clon.confirmarPromocion(fechaPromocion.plusDays(10));

        assertAll(
                () -> assertTrue(clon.tieneMateriaAprobada()),
                () -> assertFalse(situacion.tieneMateriaAprobada()),
                () -> assertTrue(situacion.tienePromocionPendiente())
        );
    }

    @Test
    void clonTieneFinalesIndependientes() {
        situacion.iniciarCursada();
        situacion.regularizar();
        SituacionAcademica clon = situacion.clone();
        clon.registrarFinal(7, LocalDate.of(2026, 12, 10));
        assertAll(
                () -> assertEquals(1, clon.getCantidadFinalesRendidos()),
                () -> assertEquals(0, situacion.getCantidadFinalesRendidos()),
                () -> assertFalse(situacion.tieneMateriaAprobada())
        );
    }
}
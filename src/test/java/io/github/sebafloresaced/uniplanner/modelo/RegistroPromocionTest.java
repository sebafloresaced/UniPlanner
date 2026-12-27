package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroPromocion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RegistroPromocionTest {
    private RegistroPromocion promocion;
    private LocalDate fechaPromocion;
    private LocalDate fechaConfirmacion;

    @BeforeEach
    void setUp() {
        fechaPromocion = LocalDate.of(2026, 11, 20);
        fechaConfirmacion = LocalDate.of(2026, 12, 15);
        promocion = new RegistroPromocion(8, fechaPromocion);
    }

    // Creación
    @Test
    void crearRegistroPromocionCorrectamente() {
        assertAll(
                () -> assertEquals(8, promocion.getNota()),
                () -> assertEquals(fechaPromocion, promocion.getFecha())
        );
    }

    @Test
    void promocionInicialmentePendiente() {
        assertFalse(promocion.estaAprobada());
    }

    // Validación de atributos
    @Test
    void rechazarFechaNula() {
        assertThrows(NullPointerException.class, () -> new RegistroPromocion(8, null));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1, -0.1, 10.1, 11, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rechazarNotaInvalida(double nota) {
        assertThrows(IllegalArgumentException.class, () -> new RegistroPromocion(nota, fechaPromocion));
    }

    // Confirmación
    @Test
    void confirmarPromocionCorrectamente() {
        promocion.confirmar(fechaConfirmacion);
        assertTrue(promocion.estaAprobada());
    }

    @Test
    void confirmarPromocionEnMismaFecha() {
        promocion.confirmar(fechaPromocion);
        assertTrue(promocion.estaAprobada());
    }

    @Test
    void rechazarConfirmacionConFechaAnterior() {
        LocalDate fechaAnterior = fechaPromocion.minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> promocion.confirmar(fechaAnterior));
        assertFalse(promocion.estaAprobada());
    }

    @Test
    void rechazarConfirmacionConFechaNula() {
        assertThrows(NullPointerException.class, () -> promocion.confirmar(null));
        assertFalse(promocion.estaAprobada());
    }

    @Test
    void rechazarSegundaConfirmacion() {
        promocion.confirmar(fechaConfirmacion);
        assertThrows(IllegalStateException.class, () -> promocion.confirmar(fechaConfirmacion.plusDays(1)));
        assertTrue(promocion.estaAprobada());
    }

    // Integridad de los datos
    @Test
    void conservarNotaLuegoDeConfirmar() {
        promocion.confirmar(fechaConfirmacion);
        assertEquals(8, promocion.getNota());
    }

    @Test
    void conservarFechaOriginalLuegoDeConfirmar() {
        promocion.confirmar(fechaConfirmacion);
        assertEquals(fechaPromocion, promocion.getFecha());
    }

    @Test
    void permitirConfirmacionLuegoDeIntentoFallido() {
        assertThrows(IllegalArgumentException.class,
                () -> promocion.confirmar(fechaPromocion.minusDays(1)));
        assertDoesNotThrow(
                () -> promocion.confirmar(fechaConfirmacion));
        assertTrue(promocion.estaAprobada());
    }

    // Fecha de aprobación
    @Test
    void promocionPendienteNoTieneFechaAprobacion() {
        RegistroPromocion registro = new RegistroPromocion(
                8, LocalDate.of(2026, 11, 20));

        assertTrue(registro.getFechaAprobacion().isEmpty());
    }

    @Test
    void obtenerFechaAprobacionDePromocionConfirmada() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        LocalDate confirmacion = LocalDate.of(2026, 12, 10);
        RegistroPromocion registro = new RegistroPromocion(8, fecha);
        registro.confirmar(confirmacion);
        assertEquals(Optional.of(confirmacion), registro.getFechaAprobacion());
    }

    @Test
    void conservarFechaOriginalAlConfirmarPromocion() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        LocalDate confirmacion = LocalDate.of(2026, 12, 10);
        RegistroPromocion registro = new RegistroPromocion(8, fecha);
        registro.confirmar(confirmacion);
        assertAll(
                () -> assertEquals(fecha, registro.getFecha()),
                () -> assertEquals(Optional.of(confirmacion), registro.getFechaAprobacion())
        );
    }
}
package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.modelo.registros.RegistroFinal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RegistroFinalTest {
    private RegistroFinal finalAprobado;
    private RegistroFinal finalDesaprobado;
    private LocalDate fecha;

    @BeforeEach
    void setUp() {
        fecha = LocalDate.of(2026, 12, 15);
        finalAprobado = new RegistroFinal(7, fecha);
        finalDesaprobado = new RegistroFinal(3, fecha);
    }

    // Creación
    @Test
    void crearRegistroFinalCorrectamente() {
        assertAll(
                () -> assertEquals(7, finalAprobado.getNota()),
                () -> assertEquals(fecha, finalAprobado.getFecha()),
                () -> assertEquals(3, finalDesaprobado.getNota()),
                () -> assertEquals(fecha, finalDesaprobado.getFecha())
        );
    }

    @Test
    void rechazarFechaNula() {
        assertThrows(NullPointerException.class, () -> new RegistroFinal(7, null));
    }

    // Validación de notas
    @ParameterizedTest
    @ValueSource(doubles = {-10, -1, -0.1})
    void rechazarNotaInferiorAlMinimo(double nota) {
        assertThrows(IllegalArgumentException.class, () -> new RegistroFinal(nota, fecha));
    }

    @ParameterizedTest
    @ValueSource(doubles = {10.1, 11, 100})
    void rechazarNotaSuperiorAlMaximo(double nota) {
        assertThrows(IllegalArgumentException.class, () -> new RegistroFinal(nota, fecha));
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
    })
    void rechazarNotaNoFinita(double nota) {
        assertThrows(IllegalArgumentException.class, () -> new RegistroFinal(nota, fecha));
    }

    // Condición de aprobación
    @ParameterizedTest
    @CsvSource({
            "1, false",
            "2, false",
            "3, false",
            "3.99, false",
            "4, true",
            "4.01, true",
            "5, true",
            "7, true",
            "10, true"
    })
    void determinarAprobacionSegunNota(double nota, boolean esperado) {
        RegistroFinal registro = new RegistroFinal(nota, fecha);
        assertEquals(esperado, registro.estaAprobada());
    }

    // Fecha de aprobación
    @Test
    void obtenerFechaAprobacionDeFinalAprobado() {
        LocalDate fecha = LocalDate.of(2026, 12, 10);
        RegistroFinal registro = new RegistroFinal(7, fecha);
        assertEquals(Optional.of(fecha), registro.getFechaAprobacion());
    }

    @Test
    void finalDesaprobadoNoTieneFechaAprobacion() {
        RegistroFinal registro = new RegistroFinal(3, LocalDate.of(2026, 12, 10));
        assertTrue(registro.getFechaAprobacion().isEmpty());
    }
}
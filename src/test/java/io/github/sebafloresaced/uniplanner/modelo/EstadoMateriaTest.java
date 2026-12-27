package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.TransicionInvalidaException;
import io.github.sebafloresaced.uniplanner.modelo.estados.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EstadoMateriaTest {

    @ParameterizedTest(name = "{0} rechaza {1}")
    @MethodSource("transicionesInvalidas")
    void rechazarTransicionInvalida(String estado, String operacion, Executable accion) {
        assertThrows(TransicionInvalidaException.class, accion);
    }

    // Cada fila define qué operaciones debe rechazar un estado.
    // Se prueban por separado las dos variantes de promocionar(boolean).
    static Stream<Arguments> transicionesInvalidas() {
        return Stream.of(
                caso("SinIniciar", "desaprobarCursada()", () -> new SinIniciar().desaprobarCursada()),
                caso("SinIniciar", "regularizar()", () -> new SinIniciar().regularizar()),
                caso("SinIniciar", "promocionar(true)", () -> new SinIniciar().promocionar(true)),
                caso("SinIniciar", "promocionar(false)", () -> new SinIniciar().promocionar(false)),
                caso("SinIniciar", "aprobarFinal()", () -> new SinIniciar().aprobarFinal()),
                caso("SinIniciar", "desaprobarFinal()", () -> new SinIniciar().desaprobarFinal()),
                caso("SinIniciar", "confirmarPromocion()", () -> new SinIniciar().confirmarPromocion()),

                caso("EnCurso", "iniciarCursada()", () -> new EnCurso().iniciarCursada()),
                caso("EnCurso", "aprobarFinal()", () -> new EnCurso().aprobarFinal()),
                caso("EnCurso", "desaprobarFinal()", () -> new EnCurso().desaprobarFinal()),
                caso("EnCurso", "confirmarPromocion()", () -> new EnCurso().confirmarPromocion()),

                caso("Regularizada", "iniciarCursada()", () -> new Regularizada().iniciarCursada()),
                caso("Regularizada", "desaprobarCursada()", () -> new Regularizada().desaprobarCursada()),
                caso("Regularizada", "regularizar()", () -> new Regularizada().regularizar()),
                caso("Regularizada", "promocionar(true)", () -> new Regularizada().promocionar(true)),
                caso("Regularizada", "promocionar(false)", () -> new Regularizada().promocionar(false)),
                caso("Regularizada", "confirmarPromocion()", () -> new Regularizada().confirmarPromocion()),

                caso("PromocionPendiente", "iniciarCursada()", () -> new PromocionPendiente().iniciarCursada()),
                caso("PromocionPendiente", "desaprobarCursada()", () -> new PromocionPendiente().desaprobarCursada()),
                caso("PromocionPendiente", "regularizar()", () -> new PromocionPendiente().regularizar()),
                caso("PromocionPendiente", "promocionar(true)", () -> new PromocionPendiente().promocionar(true)),
                caso("PromocionPendiente", "promocionar(false)", () -> new PromocionPendiente().promocionar(false)),
                caso("PromocionPendiente", "aprobarFinal()", () -> new PromocionPendiente().aprobarFinal()),
                caso("PromocionPendiente", "desaprobarFinal()", () -> new PromocionPendiente().desaprobarFinal()),

                caso("Aprobada", "iniciarCursada()", () -> new Aprobada().iniciarCursada()),
                caso("Aprobada", "desaprobarCursada()", () -> new Aprobada().desaprobarCursada()),
                caso("Aprobada", "regularizar()", () -> new Aprobada().regularizar()),
                caso("Aprobada", "promocionar(true)", () -> new Aprobada().promocionar(true)),
                caso("Aprobada", "promocionar(false)", () -> new Aprobada().promocionar(false)),
                caso("Aprobada", "aprobarFinal()", () -> new Aprobada().aprobarFinal()),
                caso("Aprobada", "desaprobarFinal()", () -> new Aprobada().desaprobarFinal()),
                caso("Aprobada", "confirmarPromocion()", () -> new Aprobada().confirmarPromocion())
        );
    }

    private static Arguments caso(String estado, String operacion, Executable accion) {
        return Arguments.of(estado, operacion, accion);
    }
}

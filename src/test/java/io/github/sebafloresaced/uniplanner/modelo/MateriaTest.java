package io.github.sebafloresaced.uniplanner.modelo;

import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaCircularException;
import io.github.sebafloresaced.uniplanner.excepciones.CorrelativaDuplicadaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class MateriaTest {
    private Materia materiaA;
    private Materia materiaB;
    private Materia materiaC;

    @BeforeEach // se ejecuta antes de cada test
    void setUp() {
        materiaA = new Materia("A", "Programación A", 1, 1, 6);
        materiaB = new Materia("B", "Programación B", 1, 2, 6);
        materiaC = new Materia("C", "Programación C", 2, 1, 6);
    }

    // Validación de atributos
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarCodigoVacio(String codigo) {
        assertThrows(IllegalArgumentException.class, () -> new Materia(codigo, "Prueba", 1, 1, 6));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void rechazarNombreVacio(String nombre) {
        assertThrows(IllegalArgumentException.class, () -> new Materia("D", nombre, 1, 1, 6));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void rechazarAnioInvalido(int anio) {
        assertThrows(IllegalArgumentException.class, () -> new Materia("D", "Prueba", anio, 1, 6));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 3})
    void rechazarCuatrimestreInvalido(int cuatrimestre) {
        assertThrows(IllegalArgumentException.class, () -> new Materia("D", "Prueba", 1, cuatrimestre, 6));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void rechazarHorasSemanalesInvalidas(int hs) {
        assertThrows(IllegalArgumentException.class, () -> new Materia("D", "Prueba", 1, 1, hs));
    }

    // Igualdad
    @Test
    void materiasConMismoCodigoSonIguales() {
        Materia m1 = new Materia("P1", "Programación A", 1, 1, 6);
        Materia m2 = new Materia(new String("P1"), "Programación A", 1, 1, 6);
        assertEquals(m1, m2);
    }

    @Test
    void materiasConDistintoCodigoSonDiferentes() {
        assertNotEquals(materiaA, materiaB);
    }

    @Test
    void materiasIgualesTienenMismoHashCode() {
        Materia otra = new Materia("A", "Otra materia", 3, 2, 8);
        assertEquals(materiaA.hashCode(), otra.hashCode());
    }

    // Correlatividades
    @Test
    void agregarCorrelativaCorrectamente() {
        materiaB.agregarCorrelativa(materiaA);
        assertTrue(materiaB.getCorrelativas().contains(materiaA));
    }

    @Test
    void rechazarCorrelativaDuplicada() {
        materiaB.agregarCorrelativa(materiaA);
        assertThrows(CorrelativaDuplicadaException.class,
                () -> materiaB.agregarCorrelativa(materiaA));
        // Ejecuta el metodo agregarCorrelativa y espera la Excepcion indicada
    }

    @Test
    void rechazarAutorreferencia() {
        assertThrows(CorrelativaCircularException.class, () -> materiaA.agregarCorrelativa(materiaA));
        assertTrue(materiaA.getCorrelativas().isEmpty());
    }

    @Test
    void rechazarDependenciaCircularDirecta() {
        materiaA.agregarCorrelativa(materiaB);
        assertThrows(CorrelativaCircularException.class,
                () -> materiaB.agregarCorrelativa(materiaA));
        assertTrue(materiaB.getCorrelativas().isEmpty());
    }

    @Test
    void rechazarDependenciaCircularIndirecta() {
        materiaA.agregarCorrelativa(materiaB);
        materiaB.agregarCorrelativa(materiaC);
        assertThrows(CorrelativaCircularException.class,
                () -> materiaC.agregarCorrelativa(materiaA));
        assertTrue(materiaC.getCorrelativas().isEmpty());
    }

    // Clonación
    @Test
    void clonEsInstanciaDiferente() {
        Materia clon = materiaA.clone();
        assertNotSame(materiaA, clon);
    }

    @Test
    void clonConservaCodigo() {
        Materia clon = materiaA.clone();
        assertEquals(materiaA.getCodigo(), clon.getCodigo());
    }

    @Test
    void clonNoConservaCorrelativas() {
        materiaB.agregarCorrelativa(materiaA);
        Materia clon = materiaB.clone();
        assertTrue(clon.getCorrelativas().isEmpty());
        assertTrue(materiaB.getCorrelativas().contains(materiaA));
    }

    @Test
    void clonEsIndependiente() {
        Materia clon = materiaB.clone();
        clon.agregarCorrelativa(materiaA);
        assertTrue(clon.getCorrelativas().contains(materiaA));
        assertTrue(materiaB.getCorrelativas().isEmpty());
    }
}
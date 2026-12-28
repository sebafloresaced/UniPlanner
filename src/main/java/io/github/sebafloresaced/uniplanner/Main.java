package io.github.sebafloresaced.uniplanner;

import io.github.sebafloresaced.uniplanner.consola.MenuConsola;
import io.github.sebafloresaced.uniplanner.modelo.Estudiante;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Estudiante estudiante = crearEstudianteDeEjemplo();
        try (Scanner entrada = new Scanner(System.in)) {
            new MenuConsola(estudiante, entrada, System.out).ejecutar();
        }
    }

    private static Estudiante crearEstudianteDeEjemplo() {
        PlanEstudios plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("A", "Programación A", 1, 1, 6));
        plan.agregarMateria(new Materia("B", "Programación B", 1, 2, 6));
        plan.agregarCorrelativa("B", "A");
        plan.cerrarPlan();
        return new Estudiante("Ana", "Pérez", "123", plan);
    }
}

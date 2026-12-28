package io.github.sebafloresaced.uniplanner.consola;

import io.github.sebafloresaced.uniplanner.excepciones.UniPlannerException;
import io.github.sebafloresaced.uniplanner.modelo.Estudiante;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import java.io.PrintStream;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Presenta consultas y operaciones de cursada para un estudiante. */
public class MenuConsola {
    private final Estudiante estudiante;
    private final Scanner entrada;
    private final PrintStream salida;

    public MenuConsola(Estudiante estudiante, Scanner entrada, PrintStream salida) {
        this.estudiante = estudiante;
        this.entrada = entrada;
        this.salida = salida;
    }

    /** Atiende opciones hasta recibir un cero o llegar al fin de la entrada. */
    public void ejecutar() {
        salida.println("UniPlanner · " + estudiante.getNombreCompleto());
        salida.println("Sesión de ejemplo. Los cambios se pierden al salir.");
        while (true) {
            mostrarMenu();
            if (!entrada.hasNextLine()) return;
            String opcion = entrada.nextLine().strip();
            try {
                switch (opcion) {
                    case "1" -> mostrarAvance();
                    case "2" -> mostrarMaterias(estudiante.getMateriasHabilitadas());
                    case "3" -> mostrarMaterias(estudiante.getFinalesHabilitados());
                    case "4", "5" -> registrarCursada(opcion);
                    case "0" -> { return; }
                    default -> salida.println("Elegí una opción de 0 a 5.");
                }
            } catch (UniPlannerException e) {
                String mensaje = e.getMessage();
                salida.println(mensaje == null || mensaje.isBlank()
                        ? "El estado actual de la materia impide esa operación." : mensaje);
            }
        }
    }

    private void mostrarMenu() {
        salida.println();
        salida.println("1. Consultar avance");
        salida.println("2. Ver materias habilitadas para cursar");
        salida.println("3. Ver finales habilitados");
        salida.println("4. Iniciar cursada");
        salida.println("5. Regularizar materia");
        salida.println("0. Salir");
        salida.print("Opción > ");
    }

    private void mostrarAvance() {
        salida.printf("Materias aprobadas: %d de %d (%.1f%%)%n",
                estudiante.getCantidadMateriasAprobadas(),
                estudiante.getPlanEstudios().getCantidadMaterias(),
                estudiante.getPorcentajeAvance());
        salida.println("Finales pendientes: " + estudiante.getCantidadFinalesPendientes());
    }

    private void mostrarMaterias(List<Materia> materias) {
        if (materias.isEmpty()) {
            salida.println("No hay materias habilitadas para esta consulta.");
            return;
        }
        materias.stream()
                .sorted(Comparator.comparing(Materia::getCodigo))
                .forEach(m -> salida.println(m.getCodigo() + " - " + m.getNombre()));
    }

    private void registrarCursada(String opcion) {
        salida.print("Código de materia > ");
        if (!entrada.hasNextLine()) return;
        String codigo = entrada.nextLine().strip().toUpperCase(Locale.ROOT);
        if (opcion.equals("4")) {
            estudiante.iniciarCursada(codigo);
            salida.println("Cursada iniciada.");
        } else {
            estudiante.regularizar(codigo);
            salida.println("Materia regularizada.");
        }
    }
}

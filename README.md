# UniPlanner

[![CI](https://github.com/sebafloresaced/UniPlanner/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/sebafloresaced/UniPlanner/actions/workflows/ci.yml)

UniPlanner es un proyecto en Java para consultar qué materias podés cursar, qué finales tenés habilitados y cuánto avanzaste en tu carrera según tu plan de estudios.

**Estado del proyecto** · El modelo académico funciona en memoria y cuenta con pruebas automatizadas. La interfaz de usuario y el guardado de datos entre sesiones están pendientes.

## Cómo funcionan las correlativas

Supongamos que Programación B requiere Programación A. Con A regularizada ya podés cursar B. Si promocionás B antes de aprobar el final de A, la promoción queda pendiente. Al aprobar A, UniPlanner confirma B automáticamente y revisa si eso permite confirmar otras promociones.

| Operación | Requisito |
|---|---|
| Iniciar una cursada | La materia está sin iniciar y todas las correlativas tienen la cursada aprobada. |
| Rendir un final | La materia está regularizada y todas las correlativas están aprobadas. |
| Aprobar por final | La nota del examen es de 4 o más. Un aplazo conserva la regularidad. |
| Confirmar una promoción | Todas las correlativas están aprobadas. La fecha efectiva es la más reciente entre la promoción y esas aprobaciones. |

El historial distingue los **finales pendientes** de los **finales habilitados**. Una materia regularizada puede tener el final pendiente aunque todavía falte aprobar una correlativa. También calcula el porcentaje de avance y los promedios con y sin aplazos.

## Probar el proyecto

Necesitás un JDK 21 y Maven. Desde una terminal, ejecutá estos comandos.

```bash
git clone https://github.com/sebafloresaced/UniPlanner.git
cd UniPlanner
mvn clean verify
```

Maven compila el proyecto, ejecuta las pruebas de JUnit 5 y genera el informe de cobertura de JaCoCo en `target/site/jacoco/index.html`. Para ejecutar únicamente las pruebas, usá `mvn test`.

### Integración continua

[GitHub Actions](https://github.com/sebafloresaced/UniPlanner/actions/workflows/ci.yml) ejecuta las pruebas con Java 21 en cada push y en las pull requests hacia `main`. Para consultar la cobertura, abrí una ejecución exitosa, descargá `cobertura-jacoco` en la sección **Artifacts** y abrí `index.html` después de extraer el ZIP. Los informes se conservan durante 14 días.

## Ejemplo de uso

Guardá el siguiente ejemplo como `Ejemplo.java` en la raíz del proyecto. Después de compilar con Maven, ejecutalo con `java -cp target/classes Ejemplo.java`.

```java
import io.github.sebafloresaced.uniplanner.modelo.Estudiante;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import java.time.LocalDate;

public class Ejemplo {
    public static void main(String[] args) {
        PlanEstudios plan = new PlanEstudios("Ingeniería Informática");
        plan.agregarMateria(new Materia("A", "Programación A", 1, 1, 6));
        plan.agregarMateria(new Materia("B", "Programación B", 1, 2, 6));
        plan.agregarCorrelativa("B", "A");
        plan.cerrarPlan();

        Estudiante ana = new Estudiante("Ana", "Pérez", "123", plan);
        ana.iniciarCursada("A");
        ana.regularizar("A");
        ana.iniciarCursada("B");
        ana.promocionar("B", 8, LocalDate.of(2026, 11, 20));
        System.out.println(ana.getPromocionesPendientes().size()); // 1

        ana.registrarFinal("A", 7, LocalDate.of(2026, 12, 10));
        System.out.println(ana.getPromocionesPendientes().size()); // 0
        System.out.println(ana.getCantidadMateriasAprobadas());    // 2
        System.out.println(ana.getPromedioSinAplazos());           // 7.5
    }
}
```

## Diseño del modelo

- [PlanEstudios](src/main/java/io/github/sebafloresaced/uniplanner/modelo/PlanEstudios.java) reúne materias y correlativas. Una vez cerrado, varios estudiantes pueden compartirlo con historiales independientes.
- [HistorialAcademico](src/main/java/io/github/sebafloresaced/uniplanner/modelo/HistorialAcademico.java) valida requisitos y calcula estadísticas. Al registrar un final o una promoción, trabaja sobre una copia para evitar cambios parciales si falla una confirmación en cadena.
- [SituacionAcademica](src/main/java/io/github/sebafloresaced/uniplanner/modelo/SituacionAcademica.java) conserva los intentos de final y la promoción de una materia. Delega las transiciones en [EstadoMateria](src/main/java/io/github/sebafloresaced/uniplanner/modelo/estados/EstadoMateria.java) mediante el patrón State.

### Generar la documentación

Desde la raíz del proyecto, ejecutá el siguiente comando y abrí `target/apidocs/index.html`.

```bash
javadoc -locale es -private -encoding UTF-8 -d target/apidocs -sourcepath src/main/java -subpackages io.github.sebafloresaced.uniplanner
```

## Próximos pasos

- Incorporar una interfaz de consola.
- Guardar los historiales con JDBC y H2.
- Desarrollar la interfaz de escritorio y la planificación de cuatrimestres.

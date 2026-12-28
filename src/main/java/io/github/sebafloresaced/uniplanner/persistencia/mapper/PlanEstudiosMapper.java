package io.github.sebafloresaced.uniplanner.persistencia.mapper;

import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.dto.MateriaDTO;
import io.github.sebafloresaced.uniplanner.persistencia.dto.PlanEstudiosDTO;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class PlanEstudiosMapper {

    private PlanEstudiosMapper() {
    }

    public static PlanEstudiosDTO toDTO(PlanEstudios plan) {
        Objects.requireNonNull(plan, "El plan no puede ser nulo");

        List<MateriaDTO> materias = plan.getMaterias().stream()
                .sorted(Comparator.comparing(Materia::getCodigo))
                .map(PlanEstudiosMapper::toDTO)
                .toList();

        return new PlanEstudiosDTO(plan.getNombre(), materias, plan.estaCerrado());
    }

    public static PlanEstudios toModelo(PlanEstudiosDTO dto) {
        Objects.requireNonNull(dto, "El DTO no puede ser nulo");
        PlanEstudios plan = new PlanEstudios(dto.getNombre());

        // Primera pasada: crear todas las materias
        for (MateriaDTO materiaDTO : dto.getMaterias()) {
            plan.agregarMateria(toModelo(materiaDTO));
        }

        // Segunda pasada: establecer las correlatividades
        for (MateriaDTO materiaDTO : dto.getMaterias()) {
            for (String codigo : materiaDTO.getCorrelativas()) {
                plan.agregarCorrelativa(materiaDTO.getCodigo(), codigo);
            }
        }

        if (dto.isCerrado())
            plan.cerrarPlan();

        return plan;
    }

    private static MateriaDTO toDTO(Materia materia) {
        List<String> correlativas = materia.getCorrelativas().stream()
                .map(Materia::getCodigo)
                .sorted()
                .toList();

        return new MateriaDTO(
                materia.getCodigo(),
                materia.getNombre(),
                materia.getAnio(),
                materia.getCuatrimestre(),
                materia.getHorasSemanales(),
                correlativas
        );
    }

    private static Materia toModelo(MateriaDTO dto) {
        return new Materia(
                dto.getCodigo(),
                dto.getNombre(),
                dto.getAnio(),
                dto.getCuatrimestre(),
                dto.getHorasSemanales()
        );
    }
}
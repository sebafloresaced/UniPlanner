package io.github.sebafloresaced.uniplanner.persistencia.mapper;

import io.github.sebafloresaced.uniplanner.modelo.Diplomatura;
import io.github.sebafloresaced.uniplanner.modelo.Materia;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.dto.DiplomaturaDTO;
import io.github.sebafloresaced.uniplanner.persistencia.dto.MateriaDTO;
import io.github.sebafloresaced.uniplanner.persistencia.dto.PlanEstudiosDTO;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Convierte planes y sus DTO conservando las referencias mediante códigos. */
public final class PlanEstudiosMapper {
    private PlanEstudiosMapper() { }

    /** Ordena las colecciones por código para producir archivos reproducibles. */
    public static PlanEstudiosDTO toDTO(PlanEstudios plan) {
        Objects.requireNonNull(plan, "El plan no puede ser nulo");
        PlanEstudiosDTO dto = new PlanEstudiosDTO();
        dto.setNombre(plan.getNombre());
        dto.setCerrado(plan.estaCerrado());
        dto.setCreditosOptativosRequeridos(plan.getCreditosOptativosRequeridos());
        dto.setMaterias(plan.getMaterias().stream()
                .sorted(Comparator.comparing(Materia::getCodigo))
                .map(PlanEstudiosMapper::toDTO)
                .toList());
        dto.setDiplomaturas(plan.getDiplomaturas().stream()
                .sorted(Comparator.comparing(Diplomatura::getCodigo))
                .map(PlanEstudiosMapper::toDTO)
                .toList());
        return dto;
    }

    /** Reconstruye las relaciones sobre las materias del nuevo plan antes de cerrarlo. */
    public static PlanEstudios toModelo(PlanEstudiosDTO dto) {
        Objects.requireNonNull(dto, "El DTO no puede ser nulo");
        PlanEstudios plan = new PlanEstudios(dto.getNombre(), dto.getCreditosOptativosRequeridos());

        // Una materia puede mencionar una correlativa que aparece después en el JSON.
        for (MateriaDTO materia : dto.getMaterias()) {
            plan.agregarMateria(toModelo(materia));
        }

        for (MateriaDTO materia : dto.getMaterias()) {
            for (String codigo : materia.getCorrelativas()) {
                plan.agregarCorrelativa(materia.getCodigo(), codigo);
            }
        }

        for (DiplomaturaDTO diplomatura : dto.getDiplomaturas()) {
            List<String> requisitos = diplomatura.getMateriasRequeridas();
            Set<String> codigos = new HashSet<>(requisitos);
            if (codigos.size() != requisitos.size()) {
                throw new IllegalArgumentException(
                        "Hay materias repetidas en la diplomatura " + diplomatura.getCodigo());
            }
            plan.agregarDiplomatura(diplomatura.getCodigo(), diplomatura.getNombre(),
                    diplomatura.getDescripcion(), codigos);
        }

        if (dto.isCerrado()) {
            plan.cerrarPlan();
        }
        return plan;
    }

    private static MateriaDTO toDTO(Materia materia) {
        MateriaDTO dto = new MateriaDTO();
        dto.setCodigo(materia.getCodigo());
        dto.setNombre(materia.getNombre());
        dto.setAnio(materia.getAnio());
        dto.setCuatrimestre(materia.getCuatrimestre());
        dto.setHorasSemanales(materia.getHorasSemanales());
        dto.setTipo(materia.getTipo());
        dto.setCorrelativas(materia.getCorrelativas().stream()
                .map(Materia::getCodigo)
                .sorted()
                .toList());
        return dto;
    }

    private static DiplomaturaDTO toDTO(Diplomatura diplomatura) {
        DiplomaturaDTO dto = new DiplomaturaDTO();
        dto.setCodigo(diplomatura.getCodigo());
        dto.setNombre(diplomatura.getNombre());
        dto.setDescripcion(diplomatura.getDescripcion());
        dto.setMateriasRequeridas(diplomatura.getMateriasRequeridas().stream()
                .map(Materia::getCodigo)
                .sorted()
                .toList());
        return dto;
    }

    private static Materia toModelo(MateriaDTO dto) {
        return new Materia(dto.getCodigo(), dto.getNombre(), dto.getAnio(),
                dto.getCuatrimestre(), dto.getHorasSemanales(), dto.getTipo());
    }
}

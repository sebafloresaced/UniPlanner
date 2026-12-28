package io.github.sebafloresaced.uniplanner.persistencia.json;

import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.dto.PlanEstudiosDTO;
import io.github.sebafloresaced.uniplanner.persistencia.mapper.PlanEstudiosMapper;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.DeserializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class GestorPlanJSON {

    private final JsonMapper mapper;

    public GestorPlanJSON() {
        mapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    public void exportar(PlanEstudios plan, Path ruta) throws IOException {
        Objects.requireNonNull(plan, "El plan no puede ser nulo");
        Objects.requireNonNull(ruta, "La ruta no puede ser nula");
        PlanEstudiosDTO dto = PlanEstudiosMapper.toDTO(plan);
        String json = mapper.writeValueAsString(dto);
        Files.writeString(ruta, json);
    }

    public PlanEstudios importar(Path ruta) throws IOException {
        Objects.requireNonNull(ruta, "La ruta no puede ser nula");
        String json = Files.readString(ruta);
        PlanEstudiosDTO dto = mapper.readValue(json, PlanEstudiosDTO.class);
        return PlanEstudiosMapper.toModelo(dto);
    }
}
package io.github.sebafloresaced.uniplanner.persistencia.json;

import io.github.sebafloresaced.uniplanner.excepciones.FormatoPlanInvalidoException;
import io.github.sebafloresaced.uniplanner.excepciones.PersistenciaException;
import io.github.sebafloresaced.uniplanner.modelo.PlanEstudios;
import io.github.sebafloresaced.uniplanner.persistencia.dto.PlanEstudiosDTO;
import io.github.sebafloresaced.uniplanner.persistencia.mapper.PlanEstudiosMapper;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.DeserializationFeature;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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

        try {
            String json = mapper.writeValueAsString(dto);
            escribirAtomicamente(ruta, json);
        } catch (JacksonException e) {
            throw new PersistenciaException("No se pudo serializar el plan de estudios", e);
        }
    }

    public PlanEstudios importar(Path ruta) throws IOException {
        Objects.requireNonNull(ruta, "La ruta no puede ser nula");
        return deserializar(Files.readString(ruta));
    }

    public PlanEstudios cargarPredeterminado(String nombre) throws IOException {
        if (nombre == null || !nombre.matches("[a-zA-Z0-9_-]+"))
            throw new IllegalArgumentException("El identificador del plan no es válido");

        String ruta = "/planes/" + nombre + ".json";

        try (InputStream entrada = GestorPlanJSON.class.getResourceAsStream(ruta)) {
            if (entrada == null)
                throw new FileNotFoundException("No se encontró el plan " + nombre);
            String json = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            return deserializar(json);
        }
    }

    private void escribirAtomicamente(Path ruta, String json) throws IOException {
        Path destino = ruta.toAbsolutePath();
        Path directorio = destino.getParent();

        if (directorio == null)
            throw new IOException("La ruta debe indicar un archivo");

        Path temporal = Files.createTempFile(directorio, ".uniplanner-", ".tmp");

        try {
            Files.writeString(temporal, json);
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | RuntimeException error) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException | SecurityException limpieza) {
                error.addSuppressed(limpieza);
            }
            throw error;
        }
    }

    private PlanEstudios deserializar(String json) {
        PlanEstudiosDTO dto;

        try {
            dto = mapper.readValue(json, PlanEstudiosDTO.class);
        } catch (JacksonException e) {
            throw new FormatoPlanInvalidoException("El archivo no contiene un plan de estudios válido", e);
        }

        if (dto == null)
            throw new FormatoPlanInvalidoException("El archivo no contiene un plan de estudios");

        return PlanEstudiosMapper.toModelo(dto);
    }
}
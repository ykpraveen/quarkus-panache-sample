package com.example.common.api;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import java.util.Map;

@Provider
public class JsonMappingExceptionMapper implements ExceptionMapper<JsonMappingException> {

    @Override
    public Response toResponse(JsonMappingException exception) {
        List<Map<String, Object>> errors = exception.getPath().stream()
                .map(ref -> Map.<String, Object>of(
                        "field", ref.getFieldName(),
                        "from", ref.getDescription()
                ))
                .toList();

        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", 400,
                        "error", "Malformed request body: " + exception.getOriginalMessage(),
                        "path", errors
                ))
                .build();
    }
}

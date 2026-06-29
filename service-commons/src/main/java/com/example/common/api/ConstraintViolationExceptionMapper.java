package com.example.common.api;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<Map<String, Object>> violations = exception.getConstraintViolations().stream()
                .map(v -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("field", v.getPropertyPath().toString());
                    entry.put("message", v.getMessage());
                    if (v.getInvalidValue() != null) {
                        entry.put("invalidValue", v.getInvalidValue().toString());
                    }
                    return entry;
                })
                .toList();

        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", 400,
                        "error", "Validation failed",
                        "violations", violations
                ))
                .build();
    }
}

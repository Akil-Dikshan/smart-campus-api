package com.university.smartcampus.mappers;

import com.university.smartcampus.exceptions.LinkedResourceNotFoundException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Part 5.2 — Maps LinkedResourceNotFoundException to HTTP 422 Unprocessable Entity.
 *
 * Scenario: A client POSTs a new Sensor with a roomId that does not exist.
 *
 * Why 422 and not 404?
 *   404 (Not Found) indicates the *URL* of the request was not found.
 *   422 (Unprocessable Entity) indicates the request URL is valid and the JSON
 *   is syntactically correct, but the *content* is semantically invalid because
 *   a referenced resource inside the payload does not exist. This is a far more
 *   accurate description of the actual problem.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {

    private static final Logger LOGGER =
            Logger.getLogger(LinkedResourceNotFoundExceptionMapper.class.getName());

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        LOGGER.warning("422 Unprocessable Entity - LinkedResourceNotFoundException: "
                + exception.getMessage());

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "UNPROCESSABLE_ENTITY");
        error.put("status", 422);
        error.put("message", exception.getMessage());

        return Response
                .status(422)                        // 422 — no named constant in JAX-RS 2.1
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

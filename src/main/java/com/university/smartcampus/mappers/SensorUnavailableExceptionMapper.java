package com.university.smartcampus.mappers;

import com.university.smartcampus.exceptions.SensorUnavailableException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Part 5.3 — Maps SensorUnavailableException to HTTP 403 Forbidden.
 *
 * Scenario: A client attempts to POST a new reading to a sensor
 * whose status is "MAINTENANCE" or "OFFLINE".
 */
@Provider
public class SensorUnavailableExceptionMapper
        implements ExceptionMapper<SensorUnavailableException> {

    private static final Logger LOGGER =
            Logger.getLogger(SensorUnavailableExceptionMapper.class.getName());

    @Override
    public Response toResponse(SensorUnavailableException exception) {
        LOGGER.warning("403 Forbidden - SensorUnavailableException: " + exception.getMessage());

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "FORBIDDEN");
        error.put("status", 403);
        error.put("message", exception.getMessage());

        return Response
                .status(Response.Status.FORBIDDEN)  // 403
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

package com.university.smartcampus.mappers;

import com.university.smartcampus.exceptions.RoomNotEmptyException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Part 5.1 — Maps RoomNotEmptyException to HTTP 409 Conflict.
 *
 * Scenario: A client attempts to DELETE a room that still has active sensors.
 * This mapper intercepts the exception and returns a clean JSON error body
 * instead of a raw Java stack trace.
 */
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {

    private static final Logger LOGGER =
            Logger.getLogger(RoomNotEmptyExceptionMapper.class.getName());

    @Override
    public Response toResponse(RoomNotEmptyException exception) {
        LOGGER.warning("409 Conflict - RoomNotEmptyException: " + exception.getMessage());

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "CONFLICT");
        error.put("status", 409);
        error.put("message", exception.getMessage());

        return Response
                .status(Response.Status.CONFLICT)   // 409
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

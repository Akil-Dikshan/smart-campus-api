package com.university.smartcampus.mappers;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Part 5.4 — Global "Safety Net" Exception Mapper.
 *
 * Catches ANY Throwable not already handled by a more specific mapper.
 * This ensures the API NEVER leaks a raw Java stack trace or a default
 * server error page to an external consumer.
 *
 * Security rationale:
 *   Exposing stack traces reveals:
 *     - Internal class names and package structure (aids reverse engineering)
 *     - Framework and library versions (enables known-CVE attacks)
 *     - File system paths (aids path traversal attacks)
 *     - Business logic flow and variable names (aids targeted exploits)
 *   A generic 500 response reveals none of this.
 *
 * NOTE: WebApplicationException (e.g. explicit 404s thrown in code) passes
 * through this mapper but its response is used directly, not overridden,
 * because JAX-RS gives WebApplicationException priority.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER =
            Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        // If it's already a JAX-RS WebApplicationException, let its response through
        if (exception instanceof WebApplicationException) {
            return ((WebApplicationException) exception).getResponse();
        }

        // Log the exception type for server-side debugging — but NEVER in the response
        LOGGER.severe("Unhandled exception [" + exception.getClass().getName()
                + "]: " + exception.getMessage());

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "INTERNAL_SERVER_ERROR");
        error.put("status", 500);
        error.put("message",
                "An unexpected error occurred on the server. "
                + "Please contact the system administrator.");

        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR) // 500
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

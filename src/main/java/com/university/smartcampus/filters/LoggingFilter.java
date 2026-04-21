package com.university.smartcampus.filters;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Part 5.5 — API Request & Response Logging Filter.
 *
 * Implements both ContainerRequestFilter and ContainerResponseFilter
 * to provide full observability on every API call without touching
 * individual resource methods.
 *
 * Why filters over manual Logger.info() calls in every method?
 *   - Separation of concerns: logging is a cross-cutting concern, not business logic
 *   - DRY principle: one class handles logging for every endpoint automatically
 *   - Maintainability: adding/removing logging requires changing one file only
 *   - Consistency: guaranteed to fire for every request, even paths with no handler
 *   - Zero risk of forgetting to add logging to a new endpoint
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER =
            Logger.getLogger(LoggingFilter.class.getName());

    private static final String START_TIME_PROPERTY = "smartcampus.request.startTime";

    // ── Incoming request ───────────────────────────────────────────────────────

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String method = requestContext.getMethod();
        String uri    = requestContext.getUriInfo().getRequestUri().toString();

        LOGGER.info("[REQUEST]  --> " + method + " " + uri);

        // Store start time so response filter can calculate duration
        requestContext.setProperty(START_TIME_PROPERTY, System.currentTimeMillis());
    }

    // ── Outgoing response ──────────────────────────────────────────────────────

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {

        String method = requestContext.getMethod();
        String uri    = requestContext.getUriInfo().getRequestUri().toString();
        int    status = responseContext.getStatus();

        Long startTime = (Long) requestContext.getProperty(START_TIME_PROPERTY);
        long duration  = (startTime != null)
                ? System.currentTimeMillis() - startTime
                : -1;

        LOGGER.info("[RESPONSE] <-- " + status + " | " + method + " " + uri
                + " (" + duration + "ms)");
    }
}

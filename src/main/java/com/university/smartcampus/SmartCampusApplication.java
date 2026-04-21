package com.university.smartcampus;

import com.university.smartcampus.filters.LoggingFilter;
import com.university.smartcampus.mappers.GlobalExceptionMapper;
import com.university.smartcampus.mappers.LinkedResourceNotFoundExceptionMapper;
import com.university.smartcampus.mappers.RoomNotEmptyExceptionMapper;
import com.university.smartcampus.mappers.SensorUnavailableExceptionMapper;
import com.university.smartcampus.resources.RootResource;
import com.university.smartcampus.resources.RoomResource;
import com.university.smartcampus.resources.SensorResource;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

/**
 * JAX-RS Application bootstrap class.
 * Registers all resources, exception mappers, and filters.
 *
 * The @ApplicationPath annotation sets the base URL for every endpoint to /api/v1.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        // ── Resource classes ───────────────────────────────────────────────────
        classes.add(RootResource.class);
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);
        // Note: SensorReadingResource is NOT registered here — it is instantiated
        // on-demand by the sub-resource locator in SensorResource.

        // ── Exception mappers (specific first, global last) ────────────────────
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);  // catch-all — must be last

        // ── Filters ────────────────────────────────────────────────────────────
        classes.add(LoggingFilter.class);

        return classes;
    }
}

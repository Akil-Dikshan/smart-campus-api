package com.university.smartcampus.resources;

import com.university.smartcampus.dto.Room;
import com.university.smartcampus.dto.Sensor;
import com.university.smartcampus.exceptions.LinkedResourceNotFoundException;
import com.university.smartcampus.storage.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Part 3 — Sensor Operations & Part 4 (Sub-Resource Locator)
 *
 * Handles sensor creation, retrieval, and filtered search:
 *   GET  /api/v1/sensors           — list all sensors (optional ?type= filter)
 *   POST /api/v1/sensors           — register a new sensor (validates roomId)
 *
 * Sub-resource locator (Part 4.1):
 *   ANY  /api/v1/sensors/{sensorId}/readings — delegates to SensorReadingResource
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore dataStore = DataStore.getInstance();

    // ── GET /sensors ───────────────────────────────────────────────────────────

    /**
     * Returns all sensors, with optional filtering by type.
     *
     * Usage:
     *   GET /api/v1/sensors           → returns all sensors
     *   GET /api/v1/sensors?type=CO2  → returns only CO2 sensors
     *
     * The @QueryParam approach is used because filtering/searching is a modifier
     * on a collection, not a new resource path. Path parameters identify resources;
     * query parameters refine what subset of a resource to return.
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors = dataStore.getSensorsByType(type);
        return Response.ok(sensors).build();
    }

    // ── GET /sensors/{sensorId} ────────────────────────────────────────────────

    /**
     * Returns a single sensor by its ID.
     */
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = dataStore.getSensorById(sensorId);
        if (sensor == null) {
            Map<String, Object> error = buildError("NOT_FOUND", 404,
                    "Sensor with ID '" + sensorId + "' was not found.");
            return Response.status(404).entity(error).build();
        }
        return Response.ok(sensor).build();
    }

    // ── POST /sensors ──────────────────────────────────────────────────────────

    /**
     * Registers a new sensor.
     *
     * Validation (Part 3.1):
     *   The roomId in the request body MUST refer to an existing room.
     *   If the room is not found, throws LinkedResourceNotFoundException → 422.
     *
     * Side effect:
     *   On success, the new sensor's ID is added to the parent room's sensorIds list.
     *
     * @Consumes(APPLICATION_JSON) means JAX-RS will reject any request whose
     * Content-Type is not application/json with a 415 Unsupported Media Type response.
     */
    @POST
    public Response createSensor(Sensor sensor)
            throws LinkedResourceNotFoundException {

        if (sensor == null) {
            Map<String, Object> error = buildError("BAD_REQUEST", 400,
                    "Request body is missing or not valid JSON.");
            return Response.status(400).entity(error).build();
        }

        // Validate required fields
        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            throw new LinkedResourceNotFoundException(
                    "Field 'roomId' is required. Please provide a valid room ID.");
        }

        // Validate that the referenced room actually exists
        Room room = dataStore.getRoomById(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException(
                    "Cannot register sensor: Room with ID '"
                    + sensor.getRoomId() + "' does not exist in the system.");
        }

        // Assign generated ID
        String id = UUID.randomUUID().toString();
        sensor.setId(id);

        // Default status to ACTIVE if not provided
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            sensor.setStatus("ACTIVE");
        }

        dataStore.saveSensor(sensor);

        // Link sensor to its parent room
        room.getSensorIds().add(id);
        dataStore.saveRoom(room);

        URI location = URI.create("/api/v1/sensors/" + id);
        return Response.created(location).entity(sensor).build();
    }

    // ── Sub-Resource Locator (Part 4.1) ───────────────────────────────────────

    /**
     * Sub-resource locator for sensor readings.
     *
     * This method does NOT handle any HTTP method directly — it delegates
     * all requests to /sensors/{sensorId}/readings to a SensorReadingResource
     * instance. Jersey automatically dispatches GET/POST calls on that path
     * to the appropriate methods in SensorReadingResource.
     *
     * Architectural benefit: Each resource type lives in its own class,
     * keeping the codebase maintainable. Adding new sub-resources (e.g.,
     * /sensors/{id}/alerts) requires only a new class + locator method,
     * not changes to an ever-growing SensorResource.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsSubResource(
            @PathParam("sensorId") String sensorId) {

        // Validate sensor exists before handing off to sub-resource
        if (!dataStore.sensorExists(sensorId)) {
            throw new WebApplicationException(
                    Response.status(404)
                            .entity(buildError("NOT_FOUND", 404,
                                    "Sensor with ID '" + sensorId + "' was not found."))
                            .type(MediaType.APPLICATION_JSON)
                            .build()
            );
        }

        return new SensorReadingResource(sensorId);
    }

    // ── Utility ────────────────────────────────────────────────────────────────

    private Map<String, Object> buildError(String code, int status, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", code);
        error.put("status", status);
        error.put("message", message);
        return error;
    }
}

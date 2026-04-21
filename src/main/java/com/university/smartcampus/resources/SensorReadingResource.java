package com.university.smartcampus.resources;

import com.university.smartcampus.dto.Sensor;
import com.university.smartcampus.dto.SensorReading;
import com.university.smartcampus.exceptions.SensorUnavailableException;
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
 * Part 4.2 — Historical Sensor Reading Management (Sub-Resource)
 *
 * This class is NOT registered directly in SmartCampusApplication.
 * It is instantiated on-demand by the sub-resource locator in SensorResource.
 *
 * Handles:
 *   GET  /api/v1/sensors/{sensorId}/readings — retrieve reading history
 *   POST /api/v1/sensors/{sensorId}/readings — append a new reading
 *
 * Side effect on POST:
 *   Updates the parent Sensor's currentValue to the new reading's value,
 *   keeping data consistent across the API.
 *
 * Status constraint (Part 5.3):
 *   POST is rejected with 403 Forbidden if the sensor is in MAINTENANCE status.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final DataStore dataStore = DataStore.getInstance();

    /**
     * Constructor called by the SensorResource sub-resource locator.
     * The sensorId is bound at construction time so every method knows
     * which sensor's readings to operate on.
     */
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // ── GET /sensors/{sensorId}/readings ──────────────────────────────────────

    /**
     * Returns the complete reading history for this sensor.
     * Returns an empty list if no readings have been recorded yet.
     */
    @GET
    public Response getReadings() {
        List<SensorReading> history = dataStore.getReadingsBySensorId(sensorId);
        return Response.ok(history).build();
    }

    // ── POST /sensors/{sensorId}/readings ─────────────────────────────────────

    /**
     * Appends a new reading to this sensor's history.
     *
     * Rules:
     *   - Sensor must NOT be in MAINTENANCE status (throws SensorUnavailableException → 403)
     *   - Sensor must NOT be OFFLINE (throws SensorUnavailableException → 403)
     *   - A UUID is auto-generated for the reading ID if not provided
     *   - The timestamp defaults to the current epoch milliseconds if not provided
     *
     * Side effect:
     *   Updates the parent Sensor object's currentValue field to match this reading's value.
     */
    @POST
    public Response addReading(SensorReading reading)
            throws SensorUnavailableException {

        if (reading == null) {
            Map<String, Object> error = buildError("BAD_REQUEST", 400,
                    "Request body is missing or not valid JSON.");
            return Response.status(400).entity(error).build();
        }

        Sensor sensor = dataStore.getSensorById(sensorId);
        if (sensor == null) {
            Map<String, Object> error = buildError("NOT_FOUND", 404,
                    "Sensor with ID '" + sensorId + "' was not found.");
            return Response.status(404).entity(error).build();
        }

        // Status constraint — block readings from unavailable sensors
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is currently under MAINTENANCE "
                    + "and cannot accept new readings. Please try again later."
            );
        }

        if ("OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is OFFLINE "
                    + "and cannot accept new readings."
            );
        }

        // Auto-generate ID if not provided
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }

        // Auto-set timestamp to now if not provided
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Persist the reading
        dataStore.addReading(sensorId, reading);

        // ── Side effect: update parent sensor's currentValue ──────────────────
        sensor.setCurrentValue(reading.getValue());
        dataStore.updateSensor(sensor);

        URI location = URI.create("/api/v1/sensors/" + sensorId
                + "/readings/" + reading.getId());
        return Response.created(location).entity(reading).build();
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

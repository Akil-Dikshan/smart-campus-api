package com.university.smartcampus.resources;

import com.university.smartcampus.dto.Room;
import com.university.smartcampus.exceptions.RoomNotEmptyException;
import com.university.smartcampus.storage.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Part 2 — Room Management
 *
 * Handles all CRUD operations for campus rooms:
 *   GET    /api/v1/rooms          — list all rooms
 *   POST   /api/v1/rooms          — create a new room
 *   GET    /api/v1/rooms/{roomId} — get a specific room
 *   DELETE /api/v1/rooms/{roomId} — delete a room (blocked if sensors exist)
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore dataStore = DataStore.getInstance();

    // ── GET /rooms ─────────────────────────────────────────────────────────────

    /**
     * Returns a list of all rooms currently registered in the system.
     */
    @GET
    public Response getAllRooms() {
        List<Room> rooms = dataStore.getAllRooms();
        return Response.ok(rooms).build();
    }

    // ── POST /rooms ────────────────────────────────────────────────────────────

    /**
     * Creates a new room.
     * Generates a UUID for the room ID and returns 201 Created with a Location header.
     */
    @POST
    public Response createRoom(Room room) {
        if (room == null) {
            Map<String, Object> error = buildError("BAD_REQUEST", 400,
                    "Request body is missing or not valid JSON.");
            return Response.status(400).entity(error).build();
        }

        if (room.getName() == null || room.getName().trim().isEmpty()) {
            Map<String, Object> error = buildError("BAD_REQUEST", 400,
                    "Field 'name' is required.");
            return Response.status(400).entity(error).build();
        }

        // Assign generated ID
        String id = UUID.randomUUID().toString();
        room.setId(id);

        // Ensure sensorIds list is initialised (never null)
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        dataStore.saveRoom(room);

        URI location = URI.create("/api/v1/rooms/" + id);
        return Response.created(location).entity(room).build();
    }

    // ── GET /rooms/{roomId} ────────────────────────────────────────────────────

    /**
     * Returns detailed metadata for a specific room.
     * Returns 404 if the room does not exist.
     */
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRoomById(roomId);
        if (room == null) {
            Map<String, Object> error = buildError("NOT_FOUND", 404,
                    "Room with ID '" + roomId + "' was not found.");
            return Response.status(404).entity(error).build();
        }
        return Response.ok(room).build();
    }

    // ── DELETE /rooms/{roomId} ─────────────────────────────────────────────────

    /**
     * Deletes a room by ID.
     *
     * Business Logic Constraint (Part 2.2):
     *   A room CANNOT be deleted if it still has sensors assigned to it.
     *   Attempting to do so throws RoomNotEmptyException → mapped to HTTP 409 Conflict.
     *
     * Idempotency:
     *   The first DELETE on an existing room returns 204 No Content.
     *   Subsequent DELETE calls on the same (now non-existent) room return 404.
     *   This means DELETE is NOT fully idempotent here — the status code changes
     *   after the first successful call, which is the semantically correct behaviour
     *   for a resource that no longer exists.
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId)
            throws RoomNotEmptyException {

        Room room = dataStore.getRoomById(roomId);

        if (room == null) {
            Map<String, Object> error = buildError("NOT_FOUND", 404,
                    "Room with ID '" + roomId + "' was not found.");
            return Response.status(404).entity(error).build();
        }

        // Safety check — block deletion if sensors are still assigned
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                    "Cannot delete room '" + roomId + "'. It still has "
                    + room.getSensorIds().size()
                    + " sensor(s) assigned. Please remove or reassign all sensors first."
            );
        }

        dataStore.deleteRoom(roomId);
        return Response.noContent().build(); // 204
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

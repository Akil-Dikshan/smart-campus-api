package com.university.smartcampus.storage;

import com.university.smartcampus.dto.Room;
import com.university.smartcampus.dto.Sensor;
import com.university.smartcampus.dto.SensorReading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton in-memory data store for the Smart Campus API.
 * Uses ConcurrentHashMap for thread-safe access without explicit synchronisation.
 * All data is lost when the server stops (no persistence layer).
 */
public class DataStore {

    // ── Singleton ──────────────────────────────────────────────────────────────
    private static final DataStore INSTANCE = new DataStore();

    public static DataStore getInstance() {
        return INSTANCE;
    }

    private DataStore() {
        // Private constructor prevents external instantiation
    }

    // ── Storage ────────────────────────────────────────────────────────────────
    private final ConcurrentHashMap<String, Room> rooms = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Sensor> sensors = new ConcurrentHashMap<>();

    // sensorId -> list of readings (thread-safe list)
    private final ConcurrentHashMap<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    // ── Room Operations ────────────────────────────────────────────────────────

    public void saveRoom(Room room) {
        rooms.put(room.getId(), room);
    }

    public Room getRoomById(String id) {
        return rooms.get(id);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public void deleteRoom(String id) {
        rooms.remove(id);
    }

    public boolean roomExists(String id) {
        return rooms.containsKey(id);
    }

    // ── Sensor Operations ──────────────────────────────────────────────────────

    public void saveSensor(Sensor sensor) {
        sensors.put(sensor.getId(), sensor);
        // Initialise empty readings list for new sensor
        readings.putIfAbsent(sensor.getId(),
                Collections.synchronizedList(new ArrayList<>()));
    }

    public Sensor getSensorById(String id) {
        return sensors.get(id);
    }

    public List<Sensor> getAllSensors() {
        return new ArrayList<>(sensors.values());
    }

    /**
     * Returns sensors filtered by type (case-insensitive).
     * Returns all sensors if type is null or empty.
     */
    public List<Sensor> getSensorsByType(String type) {
        if (type == null || type.isEmpty()) {
            return getAllSensors();
        }
        List<Sensor> result = new ArrayList<>();
        for (Sensor s : sensors.values()) {
            if (type.equalsIgnoreCase(s.getType())) {
                result.add(s);
            }
        }
        return result;
    }

    public void updateSensor(Sensor sensor) {
        sensors.put(sensor.getId(), sensor);
    }

    public void deleteSensor(String id) {
        sensors.remove(id);
        readings.remove(id);
    }

    public boolean sensorExists(String id) {
        return sensors.containsKey(id);
    }

    // ── SensorReading Operations ───────────────────────────────────────────────

    public void addReading(String sensorId, SensorReading reading) {
        readings.computeIfAbsent(sensorId,
                k -> Collections.synchronizedList(new ArrayList<>())).add(reading);
    }

    public List<SensorReading> getReadingsBySensorId(String sensorId) {
        List<SensorReading> list = readings.get(sensorId);
        if (list == null) {
            return new ArrayList<>();
        }
        // Return a snapshot to avoid ConcurrentModificationException during serialisation
        synchronized (list) {
            return new ArrayList<>(list);
        }
    }
}

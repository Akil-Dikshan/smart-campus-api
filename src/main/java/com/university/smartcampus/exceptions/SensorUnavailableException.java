package com.university.smartcampus.exceptions;

/**
 * Thrown when a POST reading is attempted on a Sensor with status MAINTENANCE or OFFLINE.
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 */
public class SensorUnavailableException extends Exception {

    public SensorUnavailableException(String message) {
        super(message);
    }

    public SensorUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

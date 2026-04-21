package com.university.smartcampus.exceptions;

/**
 * Thrown when an attempt is made to delete a Room that still has Sensors assigned to it.
 * Mapped to HTTP 409 Conflict by RoomNotEmptyExceptionMapper.
 */
public class RoomNotEmptyException extends Exception {

    public RoomNotEmptyException(String message) {
        super(message);
    }

    public RoomNotEmptyException(String message, Throwable cause) {
        super(message, cause);
    }
}

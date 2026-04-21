package com.university.smartcampus.exceptions;

/**
 * Thrown when a Sensor is created referencing a roomId that does not exist.
 * Mapped to HTTP 422 Unprocessable Entity by LinkedResourceNotFoundExceptionMapper.
 *
 * HTTP 422 is preferred over 404 here because:
 *  - The request itself is syntactically valid JSON (not malformed)
 *  - The failure is a semantic/business-logic issue — a referenced entity is missing
 *  - 404 implies the *requested URL* was not found, not a field inside the payload
 *  - 422 signals "I understood the request, but the content is logically invalid"
 */
public class LinkedResourceNotFoundException extends Exception {

    public LinkedResourceNotFoundException(String message) {
        super(message);
    }

    public LinkedResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

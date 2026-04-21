package com.smartcampus.exceptions;

/**
 * Thrown when a DELETE is attempted on a Room that still has sensors assigned.
 * Maps to HTTP 409 Conflict.
 */
public class RoomNotEmptyException extends RuntimeException {

    private final String roomId;

    public RoomNotEmptyException(String roomId) {
        super("Room '" + roomId + "' still has active sensors and cannot be deleted.");
        this.roomId = roomId;
    }

    public String getRoomId() {
        return roomId;
    }
}

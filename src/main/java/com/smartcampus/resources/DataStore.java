package com.smartcampus.resources;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central in-memory data store for the entire application.
 *
 * WHY WE USE static fields here:
 * By default, JAX-RS creates a NEW instance of each resource class per request.
 * If we stored data as instance variables, all data would be lost after each request.
 * Using static fields means the data lives at the CLASS level — one shared copy
 * for the whole application — just like a database would be shared.
 *
 * We use ConcurrentHashMap to handle multiple simultaneous requests safely
 * (prevents race conditions / data corruption).
 */
public class DataStore {

    // Rooms stored by their ID for O(1) lookups
    public static final Map<String, Room> rooms = new ConcurrentHashMap<>();

    // Sensors stored by their ID for O(1) lookups
    public static final Map<String, Sensor> sensors = new ConcurrentHashMap<>();

    // Sensor readings stored by sensorId → list of readings
    public static final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    // Private constructor - this is a utility class, not meant to be instantiated
    private DataStore() {}
}

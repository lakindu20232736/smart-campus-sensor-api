package com.smartcampus.resources;

import com.smartcampus.exceptions.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PART 4 - Sub-Resource for Sensor Readings
 *
 * This class is NOT directly registered with a @Path annotation.
 * Instead it is returned by SensorResource as a sub-resource locator.
 * It handles requests to: /api/v1/sensors/{sensorId}/readings
 *
 * WHY SUB-RESOURCE LOCATOR PATTERN?
 * Instead of putting GET/POST /sensors/{id}/readings directly inside SensorResource
 * (which would make it huge), we delegate to this dedicated class.
 * This keeps each class small, focused, and easy to test independently.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;

    // The sensorId is injected by the locator in SensorResource
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // ----------------------------------------------------------------
    // GET /api/v1/sensors/{sensorId}/readings
    // Returns the full history of readings for this sensor.
    // ----------------------------------------------------------------
    @GET
    public Response getReadings() {

        // Verify the sensor exists
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "NOT_FOUND");
            error.put("message", "Sensor with ID '" + sensorId + "' does not exist.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // Return readings (empty list if none yet)
        List<SensorReading> history = DataStore.readings.getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(history).build();
    }

    // ----------------------------------------------------------------
    // POST /api/v1/sensors/{sensorId}/readings
    // Appends a new reading for this sensor.
    //
    // SIDE EFFECT: Also updates sensor.currentValue to keep data consistent.
    // BLOCKED (403): If sensor status is "MAINTENANCE".
    // ----------------------------------------------------------------
    @POST
    public Response addReading(SensorReading reading) {

        // Verify the sensor exists
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "NOT_FOUND");
            error.put("message", "Sensor with ID '" + sensorId + "' does not exist.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // BUSINESS LOGIC: Block readings for sensors under MAINTENANCE
        // Throws SensorUnavailableException → mapped to 403 Forbidden
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(sensorId);
        }

        // Auto-generate ID and timestamp if not provided by the client
        if (reading.getId() == null || reading.getId().isBlank()) {
            reading.setId(java.util.UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Store the reading in the history list for this sensor
        DataStore.readings
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // SIDE EFFECT: Update the sensor's currentValue to the latest reading
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}

package com.smartcampus.resources;

import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PART 3 - Sensor Operations
 * Handles all operations on /api/v1/sensors
 *
 * PART 4 - Sub-Resource Locator
 * Delegates /api/v1/sensors/{id}/readings to SensorReadingResource
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // ----------------------------------------------------------------
    // GET /api/v1/sensors
    // GET /api/v1/sensors?type=CO2   ← optional type filter
    //
    // @QueryParam is better than /sensors/type/CO2 because:
    // - Query params are for FILTERING/SEARCHING existing collections
    // - Path segments are for IDENTIFYING specific resources
    // - Query params are optional by nature; path params are required
    // ----------------------------------------------------------------
    @GET
    public List<Sensor> getSensors(@QueryParam("type") String type) {

        Collection<Sensor> all = DataStore.sensors.values();

        // No filter → return everything
        if (type == null || type.isBlank()) {
            return new ArrayList<>(all);
        }

        // Filter by type (case-insensitive)
        List<Sensor> filtered = new ArrayList<>();
        for (Sensor s : all) {
            if (s.getType() != null && s.getType().equalsIgnoreCase(type)) {
                filtered.add(s);
            }
        }
        return filtered;
    }

    // ----------------------------------------------------------------
    // POST /api/v1/sensors
    // Registers a new sensor. Validates that the referenced roomId exists.
    //
    // @Consumes(APPLICATION_JSON): If a client sends text/plain or
    // application/xml, JAX-RS will reject the request with
    // 415 Unsupported Media Type BEFORE our method is even called.
    // ----------------------------------------------------------------
    @POST
    public Response addSensor(Sensor sensor) {

        // Validate required fields
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "BAD_REQUEST");
            error.put("message", "Sensor 'id' field is required.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        // Check duplicate sensor ID
        if (DataStore.sensors.containsKey(sensor.getId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "CONFLICT");
            error.put("message", "A sensor with ID '" + sensor.getId() + "' already exists.");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }

        // INTEGRITY CHECK: The roomId must reference an existing room.
        // If not, throw LinkedResourceNotFoundException → 422 Unprocessable Entity
        if (sensor.getRoomId() == null || !DataStore.rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room", sensor.getRoomId());
        }

        // Store the sensor
        DataStore.sensors.put(sensor.getId(), sensor);

        // Update the room's sensorIds list to maintain the relationship
        DataStore.rooms.get(sensor.getRoomId())
                .getSensorIds()
                .add(sensor.getId());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    // ----------------------------------------------------------------
    // GET /api/v1/sensors/{id}
    // Returns a single sensor by ID.
    // ----------------------------------------------------------------
    @GET
    @Path("/{id}")
    public Response getSensor(@PathParam("id") String id) {

        Sensor sensor = DataStore.sensors.get(id);

        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "NOT_FOUND");
            error.put("message", "Sensor with ID '" + id + "' does not exist.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        return Response.ok(sensor).build();
    }

    // ----------------------------------------------------------------
    // DELETE /api/v1/sensors/{id}
    // Removes a sensor and cleans up the room's sensorIds list.
    // ----------------------------------------------------------------
    @DELETE
    @Path("/{id}")
    public Response deleteSensor(@PathParam("id") String id) {

        Sensor sensor = DataStore.sensors.get(id);

        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "NOT_FOUND");
            error.put("message", "Sensor with ID '" + id + "' does not exist.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // Remove from sensor store
        DataStore.sensors.remove(id);

        // Remove from the room's sensorIds list to keep data consistent
        if (sensor.getRoomId() != null && DataStore.rooms.containsKey(sensor.getRoomId())) {
            DataStore.rooms.get(sensor.getRoomId()).getSensorIds().remove(id);
        }

        // Clean up any readings for this sensor too
        DataStore.readings.remove(id);

        Map<String, String> success = new HashMap<>();
        success.put("message", "Sensor '" + id + "' has been successfully deleted.");
        return Response.ok(success).build();
    }

    // ----------------------------------------------------------------
    // PART 4 - Sub-Resource Locator
    // /api/v1/sensors/{sensorId}/readings
    //
    // This method does NOT have @GET/@POST — it has no HTTP method annotation.
    // JAX-RS sees the @Path and calls this method to GET the object that
    // will handle the sub-path. It then calls the appropriate method on
    // the returned SensorReadingResource instance.
    // ----------------------------------------------------------------
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        // Delegate all /readings sub-path handling to SensorReadingResource
        return new SensorReadingResource(sensorId);
    }
}

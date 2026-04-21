package com.university.smartcampus.resources;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Part 1.2 — Discovery Endpoint
 *
 * GET /api/v1
 * Returns essential API metadata: version, contact, and a map of resource URLs.
 * This implements a basic form of HATEOAS — the client discovers all available
 * resources from the API root without needing static documentation.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class RootResource {

    @GET
    public Response getApiDiscovery() {
        Map<String, Object> discovery = new LinkedHashMap<>();
        discovery.put("name", "Smart Campus Sensor & Room Management API");
        discovery.put("version", "1.0.0");
        discovery.put("description",
                "RESTful API for managing campus rooms and IoT sensors.");
        discovery.put("contact", "smartcampus-admin@university.ac.uk");

        // Resource map — tells clients where to find each collection
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms",   "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");
        discovery.put("resources", resources);

        // Example links (basic HATEOAS)
        Map<String, String> links = new LinkedHashMap<>();
        links.put("self",    "/api/v1");
        links.put("rooms",   "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        discovery.put("_links", links);

        return Response.ok(discovery).build();
    }
}

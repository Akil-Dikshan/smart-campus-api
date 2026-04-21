package com.university.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.net.URI;
import java.util.logging.Logger;

/**
 * Entry point for the Smart Campus API.
 * Starts an embedded Grizzly HTTP server on port 8080.
 *
 * To run:
 *   mvn exec:java -Dexec.mainClass="com.university.smartcampus.Main"
 * Or after packaging:
 *   java -jar target/smart-campus-api-1.0.0-jar-with-dependencies.jar
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final String BASE_URI = "http://localhost:8080/";

    public static void main(String[] args) throws Exception {
        final HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE_URI),
                new SmartCampusApplication()
        );

        LOGGER.info("=======================================================");
        LOGGER.info("  Smart Campus API started successfully!");
        LOGGER.info("  Base URI  : " + BASE_URI);
        LOGGER.info("  Discovery : " + BASE_URI + "api/v1");
        LOGGER.info("  Rooms     : " + BASE_URI + "api/v1/rooms");
        LOGGER.info("  Sensors   : " + BASE_URI + "api/v1/sensors");
        LOGGER.info("  Press Ctrl+C to stop the server.");
        LOGGER.info("=======================================================");

        // Keep the server running until Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("Shutting down Smart Campus API...");
            server.shutdownNow();
        }));

        Thread.currentThread().join();
    }
}

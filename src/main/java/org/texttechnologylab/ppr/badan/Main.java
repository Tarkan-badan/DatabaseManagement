package org.texttechnologylab.ppr.badan;

import org.bson.Document;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;
import org.texttechnologylab.ppr.badan.data.impl.ParliamentFactory_Impl;
import org.texttechnologylab.ppr.badan.rest.RESTHandler;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

/**
 * Entry point of the application
 */

public class Main {
    private static final String APP_CONFIG = "/app.properties";
    private static final int DEFAULT_PORT = 7070;

    /**
     * class that starts the general application and  libraries
     * @param args
     */
    public static void main(String[] args) {
        ParliamentService service = new ParliamentService(new ParliamentFactory_Impl());

        if (args.length > 0 && args[0].equals("--smoke")) {
            smokeTest(service);
            return;
        }

        int port = loadPort();
        RESTHandler restHandler = new RESTHandler(service);
        restHandler.start(port);

        System.out.println("REST API:   http://localhost:" + port + "/speakers");
        System.out.println("OPENAPI:   http://localhost:" + port + "/openapi");
        System.out.println("Swagger UI:   http://localhost:" + port + "/swagger");
    }

    /**
     * Simple tests for the current implementation
     * @param service
     */
    static void smokeTest(ParliamentService service) {
        List<Speaker> speakers = service.getSpeakers(new Document(), new Document(), new Document());
        System.out.println("Speaker loaded:" + speakers.size());
        speakers.stream().limit(3).forEach(s -> System.out.println(s.toJSON().toString(2)));

        List<Speech> speeches = service.getSpeeches(new Document(), new Document(), new Document());
        System.out.println("Speeches loaded:" + speeches.size());
        speeches.stream().limit(3).forEach(s -> System.out.println(s.toJSON().toString(2)));
    }

    static int loadPort(){
        Properties properties = new Properties();
        try (InputStream in = Main.class.getResourceAsStream(APP_CONFIG)){
            if (in == null){
                return DEFAULT_PORT;
            }
            properties.load(in);
            String value = properties.getProperty("server.port", String.valueOf(DEFAULT_PORT));
            return Integer.parseInt(value.trim());
        }catch (IOException | NumberFormatException e){
            System.err.println("Could not read port from " + APP_CONFIG + ", using " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
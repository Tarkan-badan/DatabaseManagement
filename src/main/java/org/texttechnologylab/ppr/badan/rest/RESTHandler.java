package org.texttechnologylab.ppr.badan.rest;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.json.JSONArray;
import org.json.JSONObject;
import org.texttechnologylab.data.ParliamentObject;
import org.texttechnologylab.data.ParliamentService;
import org.texttechnologylab.data.Speaker;
import org.texttechnologylab.data.Speech;
import org.texttechnologylab.ppr.badan.data.impl.Speaker_Impl;
import org.texttechnologylab.ppr.badan.data.impl.Speech_Impl;
import org.texttechnologylab.ppr.badan.exception.InvalidInputException;
import org.texttechnologylab.ppr.badan.exception.NotFoundException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Rest web service for the german parliament
 * Data is coming from ParliamentService
 */
public class RESTHandler {

    private static final int DEFAULT_LIMIT = 300;
    private static final int MAX_LIMIT = 1000;

    private final ParliamentService service;
    private final Javalin app;

    /**
     * Creates the web Service with OPENAI and Swagger
     */
    public RESTHandler(ParliamentService service) {
        this.service = service;
        this.app = Javalin.create(config -> {
            config.registerPlugin(new OpenApiPlugin(openApiConfig -> {
            }));
            config.registerPlugin(new SwaggerPlugin());
        });

        app.get("/speakers", this::getSpeakers);
        app.get("/speakers/{id}", this::getSpeakerById);
        app.get("/speeches", this::getSpeeches);
        app.get("/speeches/{id}", this::getSpeechById);

        app.exception(NotFoundException.class, (e, ctx) -> sendError(ctx, 404, e.getMessage()));
        app.exception(InvalidInputException.class, (e, ctx) -> sendError(ctx, 400, e.getMessage()));
        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            sendError(ctx, 500, "Internal server error");
        });
    }

    /**
     * @param port the port to listen on
     */
    public void start(int port) {
        app.start(port);
    }

    /**
     * Stops the web server
     */
    public void stop() {
        app.stop();
    }

    /**
     * Returns the underlying Javalin app
     *
     * @return the Javalin app
     */
    public Javalin getApp() {
        return app;
    }

    // Routes

    /**
     * Lists speakers sorted by name
     *
     * @param ctx the request context
     */
    @OpenApi(
            path = "/speakers",
            methods = HttpMethod.GET,
            summary = "List speakers",
            tags = {"Speakers"},
            queryParams = {
                    @OpenApiParam(name = "party", description = "Filter by party, e.g. SPD"),
                    @OpenApiParam(name = "name", description = "Part of first or last name"),
                    @OpenApiParam(name = "limit", type = Integer.class, description = "Maximum number of results")
            },
            responses = {
                    @OpenApiResponse(status = "200", description = "List of speakers",
                            content = @OpenApiContent(from = Speaker[].class)),
                    @OpenApiResponse(status = "400", description = "Invalid query parameter")

            }
    )
    private void getSpeakers(Context ctx) {
        List<Bson> filters = new ArrayList<>();

        String party = ctx.queryParam("party");
        if (isPresent(party)) {
            filters.add(Filters.eq(Speaker_Impl.KEY_PARTY, party.trim()));
        }

        String name = ctx.queryParam("name");
        if (isPresent(name)) {
            Pattern pattern = Pattern.compile(Pattern.quote(name.trim()), Pattern.CASE_INSENSITIVE);
            filters.add(Filters.or(
                    Filters.regex(Speaker_Impl.KEY_NAME, pattern),
                    Filters.regex(Speaker_Impl.KEY_FIRST_NAME, pattern)));
        }

        List<Speaker> speakers = service.getSpeakers(new Document(), combine(filters), Sorts.ascending(Speaker_Impl.KEY_NAME, Speaker_Impl.KEY_FIRST_NAME));
        sendJson(ctx, 200, toJsonArray(speakers, readLimit(ctx)));
    }

    /**
     * Returns a single speaker
     *
     * @param ctx the request context
     */
    @OpenApi(
            path = "/speakers/{id}",
            methods = HttpMethod.GET,
            summary = "Get a speaker by ID",
            tags = {"Speakers"},
            pathParams = @OpenApiParam(name = "id", required = true, description = "ID of the speaker, e.g. 110029812"),
            responses = {
                    @OpenApiResponse(status = "200", description = "The speaker", content = @OpenApiContent(from = Speaker.class)),
                    @OpenApiResponse(status = "404", description = "No speaker with this ID")
            })
    private void getSpeakerById(Context ctx) {
        String id = ctx.pathParam("id");
        List<Speaker> found = service.getSpeakers(new Document(), idFilter(Speaker_Impl.KEY_ID,id), new Document());
        if (found.isEmpty()) {
            throw new NotFoundException("No speaker with ID " + id);
        }
        sendJson(ctx, 200, found.get(0).toJSON());
    }

    @OpenApi(
            path = "/speeches/{id}",
            methods = HttpMethod.GET,
            summary = "Get a speech by ID",
            tags = {"Speeches"},
            pathParams = @OpenApiParam(name = "id", required = true, description = "ID of the speech, e.g. 11002812_22"),
            responses = {
                    @OpenApiResponse(status = "200", description = "The speech", content = @OpenApiContent(from = Speech.class)),
                    @OpenApiResponse(status = "404", description = "No speech with this ID")
            }
    )
     private void getSpeechById(Context ctx) {
        String id = ctx.pathParam("id");
        List<Speech> found = service.getSpeeches(new Document(), idFilter(Speech_Impl.KEY_ID, id),  new Document());
        if (found.isEmpty()) {
            throw new NotFoundException("No speech with ID " + id);
        }
        sendJson(ctx, 200, found.get(0).toJSON());
    }

    @OpenApi(
            path = "/speeches",
            methods = HttpMethod.GET,
            summary = "List speeches",
            tags = {"Speeches"},
            queryParams = {
                    @OpenApiParam(name = "speaker", description = "ID of the speaker, e.g. 11002812"),
                    @OpenApiParam(name = "wp", type = Integer.class, description = "Legislative period (Wahlperiode)"),
                    @OpenApiParam(name = "limit", type = Integer.class, description = "Maximum number of results (default 300, max 1000).")

            },
            responses = {
                    @OpenApiResponse(status = "200", description = "List of speeches", content = @OpenApiContent(from = Speech[].class)),
                    @OpenApiResponse(status = "400", description = "Invalid query parameter")

            }
    )

    private void getSpeeches(Context ctx) {
        List<Bson> filters = new ArrayList<>();

        String speaker = ctx.queryParam("speaker");
        if (isPresent(speaker)) {
            filters.add(Filters.eq(Speech_Impl.KEY_SPEAKER_ID, speaker));
        }

        String wp = ctx.queryParam("wp");
        if (isPresent(wp)){
            filters.add(Filters.eq(Speech_Impl.KEY_WP, parseInt(wp, "wp")));
        }

        List<Speech> speeches = service.getSpeeches(List.of(
                Aggregates.match(combine(filters)),
                Aggregates.sort(Sorts.descending(Speech_Impl.KEY_DATE)),
                Aggregates.limit(readLimit(ctx))));
        sendJson(ctx, 200, toJsonArray(speeches, Integer.MAX_VALUE));

    }

    /**
     * Filter for an ID
     */
    private static Bson idFilter(String field, String rawId) {
        String id = rawId.trim();
        try {
            return Filters.or(Filters.eq(field, Integer.parseInt(id)), Filters.eq(field, id));
        } catch (NumberFormatException e) {
            return Filters.eq(field, id);
        }
    }
    /**
     * Combines several filters
     *
     * @param filters the filters
     * @return the combined filter
     */

    private static Bson combine(List<Bson> filters) {
        if (filters.isEmpty()) {
            return new Document();
        }
        return Filters.and(filters);
    }

    /**
     * Converts Speaker or speeches into a JSON array,
     *
     * @param
     */
    private static JSONArray toJsonArray(List<? extends ParliamentObject> objects, int limit) {
        JSONArray array = new JSONArray();
        for (int i = 0; i < objects.size() && i < limit; i++) {
            array.put(objects.get(i).toJSON());
        }
        return array;
    }

    /**
     * Reads the query parameter limit
     *
     * @param ctx the request context
     * @return the limit
     * @throws InvalidInputException if it is not a number or outside the range
     */

    private static int readLimit(Context ctx) {
        String raw = ctx.queryParam("limit");
        if(!isPresent(raw)) {
            return DEFAULT_LIMIT;
        }
        int limit = parseInt(raw, "limit");
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new InvalidInputException("'limit' must be bewtween 1 and " + MAX_LIMIT);

        }
        return limit;
    }

    /**
     * Parses a whole number from a query
     * @param text the parameter value
     * @param name the parameter name
     * @return the number
     * @throws InvalidInputException if the parameter is not a whole number
     */
    private static int parseInt(String text, String name){
        try{
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + name + " ' must be a whole number, got '" + text + "'");
        }
    }

    /**
     * Parses a date into the proper format yyyy-MM-dd
     * @param text the parameter value, may be null
     * @param name the parameter name, ised in the error
     * @return the date
     * @throws InvalidInputException
     */
    private static LocalDate parseDate(String text, String name){
        if (!isPresent(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("'" + name + "' must be a date in the following format yyyy-MM-dd,got'" + text + "'");
        }
    }

    /**
     * Checks the content of a query
     * @param value
     * @return true if it has content
     */
    private static boolean isPresent(String value){
        return value != null && !value.isBlank();
    }

    /**
     * Sends a JSON response
     * @param ctx the request contect
     * @param status the HTTP status
     * @param body a JSONObject or JSONArray
     */
    private static void sendJson(Context ctx, int status, Object body){
        ctx.status(status);
        ctx.contentType("application/json; charset=utf-8");
        ctx.result(body.toString());
    }

    private static void sendError(Context ctx, int status, String message) {
        JSONObject error = new JSONObject();
        error.put("status", status);
        error.put("error", message);
        sendJson(ctx ,status, error);
    }
}




package data_access;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import data_access.SearchExercise.ExternalExerciseApiGateway;
import entities.Exercise;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExternalExerciseApiGatewayTest {

    private HttpServer server;
    private ExternalExerciseApiGateway gateway;
    private final AtomicReference<HttpExchange> lastExchange = new AtomicReference<>();
    private final AtomicReference<HandlerFunc> handler = new AtomicReference<>();

    @FunctionalInterface
    private interface HandlerFunc {
        void handle(HttpExchange exchange) throws IOException;
    }

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            lastExchange.set(exchange);
            HandlerFunc current = handler.get();
            if (current != null) {
                current.handle(exchange);
            } else {
                sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            }
        });
        server.start();

        String baseUrl = "http://localhost:" + server.getAddress().getPort();
        gateway = new ExternalExerciseApiGateway(baseUrl);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    @Test
    void getExerciseById_returnsMappedExerciseWhenFound() {
        handler.set(exchange -> {
            assertEquals("/exercises/ex%2F101", exchange.getRequestURI().getRawPath());
            String json = "{"
                    + "\"data\": {"
                    + "\"exerciseId\": \"ex/101\","
                    + "\"name\": \"Push Up\","
                    + "\"targetMuscles\": [\"pectorals\"],"
                    + "\"equipments\": [\"body weight\"],"
                    + "\"bodyParts\": [\"chest\"],"
                    + "\"gifUrl\": \"https://example.com/pushup.gif\","
                    + "\"instructions\": [\"1. Start in plank\", \"2. Lower body\"]"
                    + "}"
                    + "}";
            sendJson(exchange, 200, json);
        });

        Exercise exercise = gateway.getExerciseById("ex/101");

        assertNotNull(exercise);
        assertEquals("ex/101", exercise.getId());
        assertEquals("Push Up", exercise.getName());
        assertEquals(List.of("pectorals"), exercise.getTargetMuscles());
        assertEquals(List.of("body weight"), exercise.getEquipments());
        assertEquals(List.of("chest"), exercise.getBodyParts());
        assertEquals("https://example.com/pushup.gif", exercise.getVideoUrl());
        assertEquals(List.of("1. Start in plank", "2. Lower body"), exercise.getInstructions());
    }

    @Test
    void getExerciseById_returnsNullOn404() {
        handler.set(exchange -> sendJson(exchange, 404, "{\"message\":\"Not found\"}"));

        assertNull(gateway.getExerciseById("missing-id"));
    }

    @Test
    void getExerciseById_throwsOnRateLimit429() {
        handler.set(exchange -> sendJson(exchange, 429, "{\"message\":\"Too many requests\"}"));

        RuntimeException ex = assertThrows(
                RuntimeException.class, () -> gateway.getExerciseById("1"));
        assertTrue(ex.getMessage().contains("429"));
    }

    @Test
    void fetchFilterLists_parseMusclesBodyPartsAndEquipments() {
        handler.set(exchange -> {
            String path = exchange.getRequestURI().getPath();
            if ("/muscles".equals(path)) {
                sendJson(exchange, 200, "{\"data\": [{\"name\": \"biceps\"}, {\"name\": \"triceps\"}]}");
            } else if ("/bodyparts".equals(path)) {
                sendJson(exchange, 200, "{\"data\": [{\"name\": \"upper arms\"}]}");
            } else if ("/equipments".equals(path)) {
                sendJson(exchange, 200, "{\"data\": [{\"name\": \"dumbbell\"}]}");
            } else {
                sendJson(exchange, 404, "{}");
            }
        });

        assertEquals(List.of("biceps", "triceps"), gateway.fetchAllMuscles());
        assertEquals(List.of("upper arms"), gateway.fetchAllBodyParts());
        assertEquals(List.of("dumbbell"), gateway.fetchAllEquipments());
    }

    @Test
    void searchExercises_buildsQueryParamsAndIgnoresAllOrBlank() {
        handler.set(exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            assertTrue(query.contains("limit=50"));
            assertTrue(query.contains("name=row"));
            assertTrue(query.contains("targetMuscles=lats"));
            assertFalse(query.contains("bodyParts="));
            assertFalse(query.contains("equipments="));

            String json = "{"
                    + "\"data\": ["
                    + "{"
                    + "\"id\": \"10\","
                    + "\"name\": \"Cable Row\","
                    + "\"targetMuscle\": \"lats\","
                    + "\"equipment\": \"cable\","
                    + "\"bodyPart\": \"back\","
                    + "\"videoUrl\": \"https://example.com/row.mp4\","
                    + "\"instructions\": [\"Pull handle to torso\"]"
                    + "}"
                    + "],"
                    + "\"meta\": { \"hasNextPage\": false }"
                    + "}";
            sendJson(exchange, 200, json);
        });

        List<Exercise> results = gateway.searchExercises("row", "All", "lats", "  ");

        assertEquals(1, results.size());
        assertEquals("10", results.get(0).getId());
        assertEquals("Cable Row", results.get(0).getName());
        assertEquals(List.of("lats"), results.get(0).getTargetMuscles());
        assertEquals(List.of("cable"), results.get(0).getEquipments());
        assertEquals(List.of("back"), results.get(0).getBodyParts());
        assertEquals("https://example.com/row.mp4", results.get(0).getVideoUrl());
    }

    @Test
    void searchExercises_followsNextCursorAcrossPages() {
        handler.set(exchange -> {
            String rawQuery = exchange.getRequestURI().getRawQuery();
            if (rawQuery != null && rawQuery.contains("after=cursor_2")) {
                String page2 = "{"
                        + "\"data\": [{ \"id\": \"2\", \"name\": \"Squat\" }],"
                        + "\"meta\": { \"hasNextPage\": false }"
                        + "}";
                sendJson(exchange, 200, page2);
            } else {
                String page1 = "{"
                        + "\"data\": [{ \"id\": \"1\", \"name\": \"Lunge\" }],"
                        + "\"meta\": { \"hasNextPage\": true, \"nextCursor\": \"cursor_2\" }"
                        + "}";
                sendJson(exchange, 200, page1);
            }
        });

        List<Exercise> results = gateway.searchExercises(null, null, null, null);

        assertEquals(2, results.size());
        assertEquals("Lunge", results.get(0).getName());
        assertEquals("Squat", results.get(1).getName());
    }

    @Test
    void searchExercises_throwsOnRepeatedCursor() {
        handler.set(exchange -> {
            String json = "{"
                    + "\"data\": [{ \"id\": \"1\", \"name\": \"Plank\" }],"
                    + "\"meta\": { \"hasNextPage\": true, \"nextCursor\": \"loop_cursor\" }"
                    + "}";
            sendJson(exchange, 200, json);
        });

        RuntimeException ex = assertThrows(
                RuntimeException.class, () -> gateway.searchExercises(null, null, null, null));
        assertTrue(ex.getMessage().contains("repeated pagination cursor"));
    }

    @Test
    void searchExercises_throwsWhenHasNextPageTrueWithoutCursor() {
        handler.set(exchange -> {
            String json = "{"
                    + "\"data\": [{ \"id\": \"1\", \"name\": \"Dip\" }],"
                    + "\"meta\": { \"hasNextPage\": true }"
                    + "}";
            sendJson(exchange, 200, json);
        });

        RuntimeException ex = assertThrows(
                RuntimeException.class, () -> gateway.searchExercises(null, null, null, null));
        assertTrue(ex.getMessage().contains("no nextCursor"));
    }
}
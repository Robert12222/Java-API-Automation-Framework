package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class ApiDiagnostics {

    private static final ObjectMapper mapper =
            new ObjectMapper();

    private static final int MAX_EXCHANGES = 50;
    private static final int MAX_BODY_LENGTH = 10000;

    private static final ThreadLocal<List<String>> exchanges =
            ThreadLocal.withInitial(ArrayList::new);

    private ApiDiagnostics() {
    }

    public static void record(String exchange) {

        List<String> history = exchanges.get();

        if (history.size() >= MAX_EXCHANGES) {
            history.remove(0);
        }

        history.add(exchange);
    }

    public static void clear() {
        exchanges.remove();
    }

    public static String getHistory() {

        return String.join(
                System.lineSeparator()
                        + System.lineSeparator(),
                exchanges.get());
    }

    public static String sanitiseBody(
            String body, boolean authenticationRequest) {

        if (authenticationRequest) {
            return "[Authentication body omitted]";
        }

        if (body == null || body.isBlank()) {
            return "[No body]";
        }

        if (body.length() > MAX_BODY_LENGTH) {
            return "[Body omitted: size limit exceeded]";
        }

        try {

            JsonNode root = mapper.readTree(body);

            redact(root);

            return mapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(root);

        } catch (Exception e) {

            return "[Non-JSON body omitted]";
        }
    }

    private static void redact(JsonNode node) {

        if (node == null) {
            return;
        }

        if (node instanceof ObjectNode objectNode) {

            Iterator<String> fields =
                    objectNode.fieldNames();

            while (fields.hasNext()) {

                String field = fields.next();

                String normalised = field
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]", "");

                if (isSensitive(normalised)) {

                    objectNode.put(field, "[REDACTED]");

                } else {

                    redact(objectNode.get(field));
                }
            }

        } else if (node instanceof ArrayNode arrayNode) {

            for (JsonNode child : arrayNode) {
                redact(child);
            }
        }
    }

    private static boolean isSensitive(String field) {

        return field.contains("password")
                || field.contains("passwd")
                || field.contains("token")
                || field.contains("secret")
                || field.contains("authorization")
                || field.contains("cookie")
                || field.contains("apikey")
                || field.contains("credential")
                || field.contains("username")
                || field.contains("firstname")
                || field.contains("lastname")
                || field.contains("email")
                || field.contains("phone")
                || field.contains("address")
                || field.contains("additionalneeds");
    }

    public static Path saveFailure(
            String testName, Throwable throwable)
            throws IOException {

        Path directory = Path.of(
                "target", "diagnostics");

        Files.createDirectories(directory);

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd_HH-mm-ss-SSS"));

        String safeName = testName.replaceAll(
                "[^a-zA-Z0-9._-]", "_");

        Path file = directory.resolve(
                safeName + "-"
                        + timestamp + "-"
                        + UUID.randomUUID()
                        + ".txt");

        StringBuilder content = new StringBuilder();

        content.append("API FAILURE DIAGNOSTICS\n");
        content.append("=======================\n\n");

        content.append("Test: ")
                .append(testName)
                .append("\n");

        content.append("Thread: ")
                .append(Thread.currentThread().getName())
                .append("\n");

        content.append("Timestamp: ")
                .append(LocalDateTime.now())
                .append("\n\n");

        if (throwable != null) {

            content.append("Exception type: ")
                    .append(throwable.getClass().getName())
                    .append("\n\n");

            content.append("Stack trace:\n");

            for (StackTraceElement frame :
                    throwable.getStackTrace()) {

                content.append("at ")
                        .append(frame)
                        .append("\n");
            }
        }

        content.append("\nHTTP EXCHANGES\n");
        content.append("==============\n\n");

        String history = getHistory();

        content.append(history.isBlank()
                ? "[No HTTP exchanges captured]"
                : history);

        Files.writeString(file, content.toString());

        return file;
    }
}

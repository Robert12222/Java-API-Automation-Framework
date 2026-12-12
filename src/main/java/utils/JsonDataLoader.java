package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public final class JsonDataLoader {

    private static final ObjectMapper objectMapper =
            new ObjectMapper();

    private JsonDataLoader() {
        // Prevent instantiation
    }

    public static JsonNode loadJson(String resourcePath) {

        try (InputStream inputStream =
                     JsonDataLoader.class
                             .getClassLoader()
                             .getResourceAsStream(resourcePath)) {

            if (inputStream == null) {
                throw new IllegalArgumentException(
                        "JSON resource not found: "
                                + resourcePath);
            }

            JsonNode jsonNode =
                    objectMapper.readTree(inputStream);

            if (jsonNode == null || jsonNode.isMissingNode()) {
                throw new IllegalArgumentException(
                        "JSON resource is empty: "
                                + resourcePath);
            }

            return jsonNode;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load JSON resource: "
                            + resourcePath, e);
        }
    }

    public static Object[][] loadTestData(
            String resourcePath) {

        JsonNode jsonData = loadJson(resourcePath);

        if (!jsonData.isArray() || jsonData.isEmpty()) {
            throw new IllegalArgumentException(
                    "Expected a non-empty JSON array: "
                            + resourcePath);
        }

        Object[][] testData =
                new Object[jsonData.size()][2];

        for (int i = 0; i < jsonData.size(); i++) {

            JsonNode dataset = jsonData.get(i);

            if (!dataset.isObject()
                    || !dataset.path("scenario").isTextual()
                    || dataset.path("scenario").asText().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid dataset at index " + i
                                + " in " + resourcePath);
            }

            testData[i][0] =
                    dataset.get("scenario").asText();

            testData[i][1] = dataset;
        }

        return testData;
    }
}

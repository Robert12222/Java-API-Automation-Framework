package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import utils.ApiDiagnostics;

import java.net.URI;
import java.util.concurrent.TimeUnit;

public class ApiDiagnosticsFilter implements Filter {

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {

        StringBuilder diagnostic = new StringBuilder();

        String path = getSafePath(request.getURI());

        boolean authenticationRequest =
                path.equals("/auth")
                        || path.endsWith("/auth");

        diagnostic.append("------------------------\n");
        diagnostic.append("HTTP REQUEST\n");

        diagnostic.append("Method: ")
                .append(request.getMethod())
                .append("\n");

        diagnostic.append("Endpoint: ")
                .append(path)
                .append("\n");

        diagnostic.append("Content-Type: ")
                .append(request.getContentType())
                .append("\n");

        diagnostic.append(
                "Other headers, cookies and query values: "
                        + "[Omitted]\n");

        Object requestBody = request.getBody();

        diagnostic.append("Request body:\n");

        diagnostic.append(
                ApiDiagnostics.sanitiseBody(
                        requestBody instanceof String
                                ? (String) requestBody
                                : null,
                        authenticationRequest));

        diagnostic.append("\n\n");

        long startTime = System.nanoTime();

        try {

            Response response =
                    context.next(request, responseSpec);

            diagnostic.append("HTTP RESPONSE\n");

            diagnostic.append("Status code: ")
                    .append(response.statusCode())
                    .append("\n");

            diagnostic.append("Response time: ")
                    .append(response.timeIn(
                            TimeUnit.MILLISECONDS))
                    .append(" ms\n");

            diagnostic.append("Content-Type: ")
                    .append(response.getContentType())
                    .append("\n");

            diagnostic.append(
                    "Other response headers: [Omitted]\n");

            diagnostic.append("Response body:\n");

            diagnostic.append(
                    ApiDiagnostics.sanitiseBody(
                            response.asString(),
                            authenticationRequest));

            diagnostic.append("\n");

            return response;

        } catch (RuntimeException | AssertionError e) {

            diagnostic.append("HTTP EXECUTION ERROR\n");

            diagnostic.append("Exception type: ")
                    .append(e.getClass().getName())
                    .append("\n");

            diagnostic.append("Elapsed time: ")
                    .append(TimeUnit.NANOSECONDS.toMillis(
                            System.nanoTime() - startTime))
                    .append(" ms\n");

            throw e;

        } finally {

            ApiDiagnostics.record(diagnostic.toString());
        }
    }

    private String getSafePath(String uri) {

        try {

            String path = URI.create(uri).getPath();

            return path == null
                    ? "[Unknown endpoint]"
                    : path;

        } catch (IllegalArgumentException e) {

            return "[Endpoint omitted]";
        }
    }
}

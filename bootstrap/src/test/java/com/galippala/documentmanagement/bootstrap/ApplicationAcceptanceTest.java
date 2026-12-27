package com.galippala.documentmanagement.bootstrap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Starts the whole application on a free port and sends the commands to {@code POST /command} over HTTP.
 */
class ApplicationAcceptanceTest {

    private static final String CREATE_HR = "{\"command\":\"create\",\"payload\":{\"path\":\"/\",\"metadata\":"
            + "{\"id\":1,\"name\":\"HR\",\"type\":\"DIRECTORY\",\"policies\":[]}}}";

    private static ConfigurableApplicationContext context;
    private static HttpClient client;
    private static URI commandUri;

    @BeforeAll
    static void startApplication() {
        context = SpringApplication.run(DocumentManagementApplication.class, "--server.port=0");
        int port = context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
        commandUri = URI.create("http://localhost:" + port + "/command");
        client = HttpClient.newHttpClient();
    }

    @AfterAll
    static void stopApplication() {
        client.close();
        context.close();
    }

    @Test
    @DisplayName("[IO-1] an empty body gets an empty answer")
    void emptyBodyGetsEmptyAnswer() throws IOException, InterruptedException {
        HttpResponse<String> response = post("");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEmpty();
    }

    @Test
    @DisplayName("[IO-1] empty and whitespace-only lines in the body are skipped")
    void emptyAndWhitespaceOnlyLinesAreSkipped() throws IOException, InterruptedException {
        HttpResponse<String> response = post("\n   \n\n");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEmpty();
    }

    @Test
    void specWalkthroughProducesExpectedOutput() throws IOException, InterruptedException, URISyntaxException {
        Path scenario = scenarioDirectory("spec-walkthrough");

        HttpResponse<String> response = post(Files.readString(scenario.resolve("input.jsonl")));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
                contentType -> assertThat(contentType).startsWith("application/x-ndjson"));
        assertThat(response.body().lines().toList())
                .containsExactlyElementsOf(Files.readAllLines(scenario.resolve("expected-output.jsonl")));
    }

    @Test
    void runsTheCommandsOfTheBodyOneAfterAnother() throws IOException, InterruptedException {
        HttpResponse<String> response = post(String.join(
                "\n",
                CREATE_HR,
                "{\"command\":\"create\",\"payload\":{\"path\":\"/HR\",\"metadata\":"
                        + "{\"id\":132,\"name\":\"notes\",\"type\":\"FILE\",\"policies\":[]}}}",
                "{\"command\":\"get-content\",\"payload\":{\"documentId\":132}}"));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("""
                {"result":true,"message":"Directory HR created"}
                {"result":true,"message":"Document notes created"}
                {"result":true,"message":{"content":""}}
                """);
    }

    @Test
    void everyRequestStartsFromAnEmptyTree() throws IOException, InterruptedException {
        HttpResponse<String> first = post(CREATE_HR);
        HttpResponse<String> second = post(CREATE_HR);

        assertThat(first.body()).isEqualTo("{\"result\":true,\"message\":\"Directory HR created\"}\n");
        assertThat(second.body()).isEqualTo(first.body());
    }

    private static HttpResponse<String> post(String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(commandUri)
                .header("Content-Type", "application/x-ndjson")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private Path scenarioDirectory(String name) throws URISyntaxException {
        String location = "/acceptance/" + name;
        URL resource =
                Objects.requireNonNull(getClass().getResource(location), "Acceptance scenario not found: " + location);
        return Path.of(resource.toURI());
    }
}

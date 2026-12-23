package com.eventify.ai;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppClient {

    public record Response(int status, String location, String body) {
    }

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public AppClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public boolean login(String email, String password) throws IOException, InterruptedException {
        Response response = post("/login", Map.of("email", List.of(email), "password", List.of(password)), true);
        return response.status() == 302 && !response.location().contains("error");
    }

    public Response get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        return toResponse(http.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    public Response post(String path, Map<String, List<String>> form, boolean withCsrf)
            throws IOException, InterruptedException {
        List<String> pairs = new ArrayList<>();
        form.forEach((name, values) -> values.forEach(value -> pairs.add(encode(name) + "=" + encode(value))));
        if (withCsrf) {
            pairs.add("_csrf=" + encode(csrfToken()));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(String.join("&", pairs)))
                .build();
        return toResponse(http.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    private String csrfToken() throws IOException, InterruptedException {
        Matcher matcher = CSRF.matcher(get("/login").body());
        return matcher.find() ? matcher.group(1) : "";
    }

    private Response toResponse(HttpResponse<String> response) {
        String location = response.headers().firstValue("Location").orElse("");
        if (location.startsWith(baseUrl)) {
            location = location.substring(baseUrl.length());
        }
        return new Response(response.statusCode(), location, response.body());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

package com.example.front.api;

import com.example.front.config.ApiConfig;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String getRaw(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(ApiConfig.BASE_URL + path))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) return res.body();
        throw new RuntimeException("GET " + path + " -> " + res.statusCode() + " : " + res.body());
    }

    public <T> T post(String path, Object body, Class<T> responseType) throws Exception {
        HttpRequest.BodyPublisher publisher;

        if (body == null) {
            publisher = HttpRequest.BodyPublishers.noBody();
        } else {
            String json = mapper.writeValueAsString(body);
            publisher = HttpRequest.BodyPublishers.ofString(json);
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(ApiConfig.BASE_URL + path))
                .POST(publisher)
                .header("Accept", "application/json");

        if (body != null) {
            builder.header("Content-Type", "application/json");
        }

        HttpRequest req = builder.build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            if (responseType == Void.class || res.body() == null || res.body().isBlank()) return null;
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("POST " + path + " -> " + res.statusCode() + " : " + res.body());
    }

    public <T> T put(String path, Object body, Class<T> responseType) throws Exception {
        HttpRequest.BodyPublisher publisher;

        if (body == null) publisher = HttpRequest.BodyPublishers.noBody();
        else publisher = HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(ApiConfig.BASE_URL + path))
                .PUT(publisher)
                .header("Accept", "application/json");

        if (body != null) builder.header("Content-Type", "application/json");

        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            if (responseType == Void.class || res.body() == null || res.body().isBlank()) return null;
            return mapper.readValue(res.body(), responseType);
        }
        throw new RuntimeException("PUT " + path + " -> " + res.statusCode() + " : " + res.body());
    }

    public void delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(ApiConfig.BASE_URL + path))
                .DELETE()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new RuntimeException("DELETE " + path + " -> " + res.statusCode() + " : " + res.body());
        }
    }

    public ObjectMapper mapper() { return mapper; }
}
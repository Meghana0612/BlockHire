package com.blockhire.desktop.service;

import com.blockhire.desktop.model.ApiEnvelope;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

public class ApiService {

    private static final String BASE_URL = "http://localhost:8080/api";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        // Ensures LocalDate/LocalDateTime serialize as ISO-8601 strings
        // ("2026-09-06") rather than numeric arrays ([2026,9,6]), matching
        // the backend's own Spring Boot Jackson defaults. Both formats are
        // actually parseable by JSR310's deserializers regardless of this
        // setting, but ISO strings make request/response traffic readable
        // when inspected directly (curl, Postman, logs).
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public <T> T get(String path, Class<T> type) {
        HttpRequest request = baseRequest(path).GET().build();
        ApiEnvelope envelope = send(request);
        return convert(envelope.getData(), type);
    }

    public <T> List<T> getList(String path, Class<T> itemType) {
        HttpRequest request = baseRequest(path).GET().build();
        ApiEnvelope envelope = send(request);
        return convertList(envelope.getData(), itemType);
    }

    public <T> T post(String path, Object body, Class<T> type) {
        HttpRequest request = baseRequest(path)
                .POST(jsonBody(body))
                .build();
        ApiEnvelope envelope = send(request);
        return convert(envelope.getData(), type);
    }

    public void post(String path, Object body) {
        HttpRequest request = baseRequest(path)
                .POST(jsonBody(body))
                .build();
        send(request);
    }

    public <T> T put(String path, Object body, Class<T> type) {
        HttpRequest request = baseRequest(path)
                .PUT(jsonBody(body))
                .build();
        ApiEnvelope envelope = send(request);
        return convert(envelope.getData(), type);
    }

    public void delete(String path) {
        HttpRequest request = baseRequest(path).DELETE().build();
        send(request);
    }

    public <T> T uploadFile(String path, File file, Class<T> type) {
        try {
            String boundary = "----BlockHireBoundary" + UUID.randomUUID();
            byte[] fileBytes = Files.readAllBytes(file.toPath());

            String header = "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getName() + "\"\r\n"
                    + "Content-Type: application/pdf\r\n\r\n";
            String footer = "\r\n--" + boundary + "--\r\n";

            byte[] headerBytes = header.getBytes();
            byte[] footerBytes = footer.getBytes();
            byte[] fullBody = new byte[headerBytes.length + fileBytes.length + footerBytes.length];
            System.arraycopy(headerBytes, 0, fullBody, 0, headerBytes.length);
            System.arraycopy(fileBytes, 0, fullBody, headerBytes.length, fileBytes.length);
            System.arraycopy(footerBytes, 0, fullBody, headerBytes.length + fileBytes.length, footerBytes.length);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fullBody))
                    .build();

            ApiEnvelope envelope = send(request);
            return convert(envelope.getData(), type);

        } catch (IOException e) {
            throw new ApiException("Failed to read file for upload: " + e.getMessage(), e);
        }
    }

    public byte[] getBytes(String path) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET()
                .build();
        try {
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= 400) {
                throw new ApiException("Failed to download file (HTTP " + response.statusCode() + ")");
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException("Cannot reach the server. Is the backend running at " + BASE_URL + "?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request was interrupted", e);
        }
    }

    private HttpRequest.Builder baseRequest(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }

    private HttpRequest.BodyPublisher jsonBody(Object body) {
        try {
            String json = objectMapper.writeValueAsString(body);
            return HttpRequest.BodyPublishers.ofString(json);
        } catch (IOException e) {
            throw new ApiException("Failed to serialize request body: " + e.getMessage(), e);
        }
    }

    private ApiEnvelope send(HttpRequest request) {
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ApiException("Cannot reach the server. Is the backend running at " + BASE_URL + "?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request was interrupted", e);
        }

        ApiEnvelope envelope;
        try {
            envelope = objectMapper.readValue(response.body(), ApiEnvelope.class);
        } catch (IOException e) {
            throw new ApiException("Unexpected server response (HTTP " + response.statusCode() + ")", e);
        }

        if (!envelope.isSuccess()) {
            throw new ApiException(envelope.getMessage() != null ? envelope.getMessage() : "Request failed");
        }

        return envelope;
    }

    private <T> T convert(JsonNode node, Class<T> type) {
        if (node == null || node.isNull()) {
            return null;
        }
        return objectMapper.convertValue(node, type);
    }

    private <T> List<T> convertList(JsonNode node, Class<T> itemType) {
        if (node == null || node.isNull()) {
            return List.of();
        }
        CollectionType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, itemType);
        return objectMapper.convertValue(node, listType);
    }
}
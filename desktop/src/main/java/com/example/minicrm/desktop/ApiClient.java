package com.example.minicrm.desktop;

import com.example.minicrm.desktop.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class ApiClient {

    private final String baseUrl;
    private final HttpClient client;
    private final ObjectMapper mapper;
    private final String authHeader;

    public ApiClient(String baseUrl, String username, String password) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder().build();
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        String raw = username + ":" + password;
        String encoded = Base64.getEncoder()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        this.authHeader = "Basic " + encoded;
    }

    private HttpRequest.Builder requestBuilder(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Authorization", authHeader);
    }

    private void ensure2xx(HttpResponse<?> response) {
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new RuntimeException("API call failed with status " + status + ": " + response.body());
        }
    }

    // ---------- LEADS ----------

    public List<LeadDto> getLeads() throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/leads")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public List<LeadDto> getOpenLeads() throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/leads/open")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public LeadDto createLead(String firstName, String lastName, String email,
                              String phone, String company, String source)
            throws IOException, InterruptedException {

        Map<String, Object> payload = Map.of(
                "firstName", firstName,
                "lastName", lastName,
                "email", email,
                "phone", phone,
                "company", company,
                "source", source
        );

        String json = mapper.writeValueAsString(payload);

        HttpRequest request = requestBuilder("/api/leads")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), LeadDto.class);
    }

    public LeadDto updateLeadStatus(Long id, LeadStatus status) throws IOException, InterruptedException {
        String path = "/api/leads/" + id + "/status?status=" + status.name();

        HttpRequest request = requestBuilder(path)
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), LeadDto.class);
    }

    public Long convertLeadToCustomer(Long id) throws IOException, InterruptedException {
        String path = "/api/leads/" + id + "/convert-to-customer";

        HttpRequest request = requestBuilder(path)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), Long.class);
    }

    // ---------- CUSTOMERS ----------

    public List<CustomerDto> getCustomers() throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/customers")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public CustomerDto createCustomer(String name, String email, String phone, String company)
            throws IOException, InterruptedException {

        Map<String, Object> payload = Map.of(
                "name", name,
                "email", email,
                "phone", phone,
                "company", company
        );

        String json = mapper.writeValueAsString(payload);

        HttpRequest request = requestBuilder("/api/customers")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), CustomerDto.class);
    }

    // ---------- ACTIVITIES ----------

    public List<ActivityDto> getActivities() throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/activities")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public List<ActivityDto> getActivitiesByLead(Long leadId) throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/activities/by-lead/" + leadId)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public List<ActivityDto> getActivitiesByCustomer(Long customerId) throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/activities/by-customer/" + customerId)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    public ActivityDto createActivityForLead(ActivityType type, String note, Long leadId)
            throws IOException, InterruptedException {

        Map<String, Object> payload = Map.of(
                "type", type.name(),
                "note", note,
                "leadId", leadId,
                "activityTime", Instant.now().toString()
        );

        String json = mapper.writeValueAsString(payload);

        HttpRequest request = requestBuilder("/api/activities")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), ActivityDto.class);
    }

    public ActivityDto createActivityForCustomer(ActivityType type, String note, Long customerId)
            throws IOException, InterruptedException {

        Map<String, Object> payload = Map.of(
                "type", type.name(),
                "note", note,
                "customerId", customerId,
                "activityTime", Instant.now().toString()
        );

        String json = mapper.writeValueAsString(payload);

        HttpRequest request = requestBuilder("/api/activities")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), ActivityDto.class);
    }

    // ---------- ANALYTICS ----------

    public List<LeadsByStatusItem> getLeadsByStatus() throws IOException, InterruptedException {
        HttpRequest request = requestBuilder("/api/leads/analytics/by-status")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ensure2xx(response);

        return mapper.readValue(response.body(), new TypeReference<>() {});
    }

    // DTO for analytics
    public static class LeadsByStatusItem {
        public LeadStatus status;
        public long count;
    }
}
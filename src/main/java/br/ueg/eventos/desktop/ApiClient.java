package br.ueg.eventos.desktop;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ApiClient {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public String get(String path) throws Exception {
        return send(request(path).header("Accept", "application/json").GET());
    }

    public String post(String path, Object body) throws Exception {
        return send(request(path)
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(bodyOf(body)));
    }

    public String put(String path, Object body) throws Exception {
        return send(request(path)
                .header("Content-Type", "application/json; charset=UTF-8")
                .PUT(bodyOf(body)));
    }

    public String delete(String path) throws Exception {
        return send(request(path).DELETE());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(REQUEST_TIMEOUT);
    }

    private HttpRequest.BodyPublisher bodyOf(Object body) throws Exception {
        String json = body != null ? mapper.writeValueAsString(body) : "{}";
        return HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
    }

    private String send(HttpRequest.Builder builder) throws Exception {
        HttpResponse<String> resp = httpClient.send(
                builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() >= 400) {
            throw new RuntimeException("Erro HTTP " + resp.statusCode() + ": " + resp.body());
        }
        return resp.body();
    }

    public <T> T fromJson(String json, Class<T> clazz) throws Exception {
        return mapper.readValue(json, clazz);
    }

    public <T> List<T> fromJsonList(String json, Class<T> clazz) throws Exception {
        return mapper.readValue(json,
                mapper.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    public List<Map<String, Object>> fromJsonMapList(String json) throws Exception {
        return mapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
    }

    public String formatarJsonBonito(String rawJson) {
        try {
            Object obj = mapper.readValue(rawJson, Object.class);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (Exception e) {
            return rawJson;
        }
    }
}

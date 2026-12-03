package org.example.aqanord;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

public class AppApiClient {
    private final RestClient client;

    public AppApiClient(String baseUrl, String apiKey) {
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new SimpleClientHttpRequestFactory())
                .defaultHeader("X-Api-Key", apiKey)
                .build();
    }

    public ResponseEntity<String> sendEndpointRequest(String body) {
        return client.post()
                .uri("/endpoint")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange((request, response) -> ResponseEntity
                        .status(response.getStatusCode())
                        .headers(response.getHeaders())
                        .body(response.bodyTo(String.class))
                );
    }
}
package com.example.cryptofullstack.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class LstmClient {

    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:8081/api/lstm";

    @Autowired
    public LstmClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> predict(String symbol) {
        String url = baseUrl + "/predict/" + symbol;
        try {
            return restTemplate.postForObject(url, null, Map.class);
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    public Map<String, Object> getLatestPrediction(String symbol) {
        String url = baseUrl + "/latest/" + symbol;
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    public Map<String, Object> getAllPredictions(String symbol) {
        String url = baseUrl + "/all/" + symbol;
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    public Map<String, Object> getStatistics() {
        String url = baseUrl + "/statistics";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    public Map<String, Object> getHealth() {
        String url = "http://localhost:8081/actuator/health";
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            return Map.of("status", "error", "message", "LSTM Service is down");
        }
    }
}

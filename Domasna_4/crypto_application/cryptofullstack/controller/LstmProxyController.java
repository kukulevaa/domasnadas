package com.example.cryptofullstack.controller;

import com.example.cryptofullstack.client.LstmClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/main-lstm")
@CrossOrigin(origins = "*", allowCredentials = "false")

public class LstmProxyController {

    private final LstmClient lstmClient;

    @Autowired
    public LstmProxyController(LstmClient lstmClient) {
        this.lstmClient = lstmClient;
    }

    @PostMapping("/predict/{symbol}")
    public ResponseEntity<Map<String, Object>> predict(@PathVariable String symbol) {
        return ResponseEntity.ok(lstmClient.predict(symbol));
    }

    @GetMapping("/latest/{symbol}")
    public ResponseEntity<Map<String, Object>> getLatestPrediction(@PathVariable String symbol) {
        return ResponseEntity.ok(lstmClient.getLatestPrediction(symbol));
    }

    @GetMapping("/all/{symbol}")
    public ResponseEntity<Map<String, Object>> getAllPredictions(@PathVariable String symbol) {
        return ResponseEntity.ok(lstmClient.getAllPredictions(symbol));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(lstmClient.getStatistics());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getLstmHealth() {
        return ResponseEntity.ok(lstmClient.getHealth());
    }
}

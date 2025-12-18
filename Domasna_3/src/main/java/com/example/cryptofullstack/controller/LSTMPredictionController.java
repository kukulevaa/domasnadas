package com.example.cryptofullstack.controller;

import com.example.cryptofullstack.service.LSTMPredictionService;
import com.example.cryptofullstack.model.LSTMPrediction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * LSTM Prediction Controller
 * REST endpoints за LSTM предвидување
 * Endpoints: 7
 */
@RestController
@RequestMapping("/api/lstm")
@CrossOrigin(origins = "*")
public class LSTMPredictionController {

    @Autowired
    private LSTMPredictionService lstmService;

    /**
     * POST /api/lstm/predict/{symbol}?csvPath=end_results.csv
     * Генерирај ново LSTM предвидување
     */
    @PostMapping("/predict/{symbol}")
    public ResponseEntity<Map<String, Object>> predictSymbol(
            @PathVariable String symbol,
            @RequestParam(required = false, defaultValue = "end_results.csv") String csvPath) {
        System.out.println("📊 Генерирање предвидување за " + symbol);
        Map<String, Object> result = lstmService.generateLSTMPrediction(symbol, csvPath);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/lstm/latest/{symbol}
     * Земи последно предвидување за симбол
     */
    @GetMapping("/latest/{symbol}")
    public ResponseEntity<Map<String, Object>> getLatestPrediction(@PathVariable String symbol) {
        Optional<LSTMPrediction> pred = lstmService.getLatestPrediction(symbol);
        Map<String, Object> response = new LinkedHashMap<>();

        if (pred.isPresent()) {
            response.put("status", "success");
            response.put("symbol", symbol);
            response.put("data", pred.get());
            response.put("metrics", Map.of(
                    "rmse", pred.get().getRmse(),
                    "mape", pred.get().getMape(),
                    "r2", pred.get().getRSquared()
            ));
        } else {
            response.put("status", "not_found");
            response.put("symbol", symbol);
            response.put("message", "Нема предвидување за " + symbol);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/lstm/all/{symbol}
     * Земи историја од сите предвидување за симбол
     */
    @GetMapping("/all/{symbol}")
    public ResponseEntity<Map<String, Object>> getAllPredictions(@PathVariable String symbol) {
        List<LSTMPrediction> predictions = lstmService.getAllPredictions(symbol);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "success");
        response.put("symbol", symbol);
        response.put("count", predictions.size());
        response.put("predictions", predictions);
        response.put("timestamp", new Date());
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/lstm/statistics
     * Земи глобална статистика
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = lstmService.getStatistics();
        stats.put("status", "success");
        return ResponseEntity.ok(stats);
    }

    /**
     * GET /api/lstm/model-info/{symbol}
     * Земи информации за модел
     */
    @GetMapping("/model-info/{symbol}")
    public ResponseEntity<Map<String, Object>> getModelInfo(@PathVariable String symbol) {
        Optional<LSTMPrediction> pred = lstmService.getLatestPrediction(symbol);
        Map<String, Object> response = new LinkedHashMap<>();

        if (pred.isPresent()) {
            LSTMPrediction p = pred.get();
            response.put("status", "success");
            response.put("symbol", symbol);
            response.put("modelInfo", Map.of(
                    "lookbackPeriod", p.getLookbackPeriod(),
                    "rmse", p.getRmse(),
                    "mape", String.format("%.2f%%", p.getMape() * 100),
                    "r2Score", String.format("%.4f", p.getRSquared()),
                    "confidence", String.format("%.2f%%", p.getConfidenceScore() * 100),
                    "lastUpdate", p.getPredictionDate()
            ));
        } else {
            response.put("status", "not_found");
            response.put("message", "Нема информации за " + symbol);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/lstm/comparison/{symbol}
     * Сравнување предвидена со trenutна цена
     */
    @GetMapping("/comparison/{symbol}")
    public ResponseEntity<Map<String, Object>> getComparison(@PathVariable String symbol) {
        Optional<LSTMPrediction> pred = lstmService.getLatestPrediction(symbol);
        Map<String, Object> response = new LinkedHashMap<>();

        if (pred.isPresent()) {
            LSTMPrediction p = pred.get();
            double difference1d = p.getPredictedPrice1D() - p.getCurrentPrice();
            double differencePercent = (difference1d / p.getCurrentPrice()) * 100;

            response.put("status", "success");
            response.put("symbol", symbol);
            response.put("comparison", Map.of(
                    "currentPrice", p.getCurrentPrice(),
                    "predictedPrice1D", p.getPredictedPrice1D(),
                    "priceDifference", difference1d,
                    "percentageDifference", String.format("%.2f%%", differencePercent),
                    "trend", p.getPredictionTrend()
            ));
        } else {
            response.put("status", "not_found");
            response.put("message", "Нема мерни podatoci");
        }
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/lstm/daily-predictions/{symbol}
     * 7-дневно предвидување
     */
    @GetMapping("/daily-predictions/{symbol}")
    public ResponseEntity<Map<String, Object>> getDailyPredictions(@PathVariable String symbol) {
        Optional<LSTMPrediction> pred = lstmService.getLatestPrediction(symbol);
        Map<String, Object> response = new LinkedHashMap<>();

        if (pred.isPresent()) {
            LSTMPrediction p = pred.get();
            response.put("status", "success");
            response.put("symbol", symbol);
            response.put("predictionsJson", p.getPredictionsJson());
            response.put("trend", p.getPredictionTrend());
            response.put("confidence", p.getConfidenceScore());
        } else {
            response.put("status", "not_found");
            response.put("message", "Нема предвидувања");
        }
        return ResponseEntity.ok(response);
    }
}
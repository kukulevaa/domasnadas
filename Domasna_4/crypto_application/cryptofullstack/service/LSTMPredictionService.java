package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.LSTMPrediction;
import com.example.cryptofullstack.repository.LstmPredictionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

/**
 * LSTM Prediction Service
 * Целосна логика за LSTM предвидување
 */
@Service
public class LSTMPredictionService {

    @Autowired
    private LstmPredictionRepository repository;

    private static final String JSON_FILE = "lstm_predictions.json";
    private static final String PYTHON_SCRIPT = "lstm_model.py";

    /**
     * Генерирај LSTM предвидување (overload 1 - default CSV)
     */
    public Map<String, Object> generateLSTMPrediction(String symbol) {
        return generateLSTMPrediction(symbol, "end_results.csv");
    }

    /**
     * Генерирај LSTM предвидување (overload 2 - custom CSV)
     * Извршува Python скрипта и вчитува резултати во база
     */
    public Map<String, Object> generateLSTMPrediction(String symbol, String csvPath) {
        Map<String, Object> response = new LinkedHashMap<>();
        try {
            System.out.println("🔄 Генерирање LSTM предвидување за " + symbol + "...");

            // 1. Изврши Python скрипта
            ProcessBuilder pb = new ProcessBuilder("python", PYTHON_SCRIPT, symbol, csvPath);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                response.put("status", "error");
                response.put("message", "Python скрипта неуспешна");
                return response;
            }

            System.out.println("✅ Python скрипта завршена");

            // 2. Прочитај JSON датотека
            File jsonFile = new File(JSON_FILE);
            if (!jsonFile.exists()) {
                response.put("status", "error");
                response.put("message", "JSON датотека не постои");
                return response;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonFile);
            JsonNode predData = root.get(symbol);

            if (predData == null || !predData.isArray() || predData.size() == 0) {
                response.put("status", "error");
                response.put("message", "Нема предвидување за " + symbol);
                return response;
            }

            JsonNode latest = predData.get(0);

            // 3. Запиши во база
            LSTMPrediction lstm = new LSTMPrediction();
            lstm.setSymbol(symbol.toUpperCase());
            lstm.setPredictionDate(LocalDateTime.now());
            lstm.setCurrentPrice(latest.has("last_price") ? latest.get("last_price").asDouble() : 0.0);
            lstm.setPredictedPrice1D(latest.has("predicted_price_1d") ? latest.get("predicted_price_1d").asDouble() : 0.0);
            lstm.setPredictedPrice7D(latest.has("average_predicted_price") ? latest.get("average_predicted_price").asDouble() : 0.0);
            lstm.setConfidenceScore(latest.has("confidence") ? latest.get("confidence").asDouble() : 0.85);
            lstm.setRmse(latest.has("rmse") ? latest.get("rmse").asDouble() : 0.0);
            lstm.setMape(latest.has("mape") ? latest.get("mape").asDouble() : 0.0);
            lstm.setRSquared(latest.has("r2_score") ? latest.get("r2_score").asDouble() : 0.0);
            lstm.setPredictionsJson(mapper.writeValueAsString(latest.get("predictions")));
            lstm.setPredictionTrend(latest.has("trend") ? latest.get("trend").asText() : "UP");
            lstm.setLookbackPeriod(latest.has("lookback_period") ? latest.get("lookback_period").asInt() : 30);

            LSTMPrediction saved = repository.save(lstm);

            System.out.println("Предвидување запишано во база");

            // 4. Врати резултат
            response.put("status", "success");
            response.put("symbol", symbol);
            response.put("prediction", toResponseMap(saved));
            response.put("timestamp", LocalDateTime.now());
            return response;

        } catch (Exception e) {
            System.out.println("Грешка: " + e.getMessage());
            response.put("status", "error");
            response.put("message", e.getMessage());
            return response;
        }
    }

    /**
     * Земи последно предвидување за симбол
     */
    public Optional<LSTMPrediction> getLatestPrediction(String symbol) {
        return repository.findFirstBySymbolOrderByPredictionDateDesc(symbol);
    }

    /**
     * Земи сите предвидување за симбол
     */
    public List<LSTMPrediction> getAllPredictions(String symbol) {
        return repository.findBySymbol(symbol);
    }

    /**
     * Земи статистика
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalPredictions", repository.count());
        stats.put("timestamp", LocalDateTime.now());
        return stats;
    }

    /**
     * Конвертирај LSTMPrediction во Response Map
     */
    private Map<String, Object> toResponseMap(LSTMPrediction lstm) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", lstm.getId());
        map.put("symbol", lstm.getSymbol());
        map.put("predictionDate", lstm.getPredictionDate());
        map.put("currentPrice", lstm.getCurrentPrice());
        map.put("predictedPrice1D", lstm.getPredictedPrice1D());
        map.put("predictedPrice7D", lstm.getPredictedPrice7D());
        map.put("rmse", lstm.getRmse());
        map.put("mape", lstm.getMape());
        map.put("rSquared", lstm.getRSquared());
        map.put("confidenceScore", lstm.getConfidenceScore());
        map.put("predictionTrend", lstm.getPredictionTrend());
        map.put("lookbackPeriod", lstm.getLookbackPeriod());
        return map;
    }
}
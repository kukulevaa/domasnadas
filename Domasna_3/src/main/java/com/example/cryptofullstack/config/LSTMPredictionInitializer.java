package com.example.cryptofullstack.config;

import com.example.cryptofullstack.model.LSTMPrediction;
import com.example.cryptofullstack.repository.LstmPredictionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * LSTM Prediction Initializer
 * Автоматско вчитување на JSON предвидување во база
 * JSON формат: lstm_predictions.json
 */
@Component
public class LSTMPredictionInitializer implements ApplicationRunner {

    @Autowired
    private LstmPredictionRepository repository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Проверка дали веќе има предвидување
        long existingCount = repository.count();

        if (existingCount > 0) {
            System.out.println("\n════════════════════════════════════════════════════");
            System.out.println("LSTM PREDICTIONS - ВЕЌЕ ПОЛНА!");
            System.out.println(" Пронајдени " + existingCount + " записи");
            System.out.println(" Пропускање на полнење...");
            System.out.println("════════════════════════════════════════════════════\n");
            return;
        }

        System.out.println("\n════════════════════════════════════════════════════");
        System.out.println("LSTM PREDICTIONS - Вчитување од JSON");
        System.out.println("════════════════════════════════════════════════════");

        try {
            // Провера дали JSON датотека постои
            File jsonFile = new File("C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\lstm_predictions.json");

            if (!jsonFile.exists()) {
                System.out.println("JSON датотека не постои: " + jsonFile.getAbsolutePath());
                System.out.println("Скокање на вчитување...");
                System.out.println("════════════════════════════════════════════════════\n");
                return;
            }

            System.out.println("JSON датотека пронајдена!");
            System.out.println("Вчитување на предвидување...\n");

            // Прочитај JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonFile);

            List<LSTMPrediction> predictions = new ArrayList<>();
            int count = 0;

            // Итерирај преку сите симболи
            Iterator<String> fieldNames = root.fieldNames();
            while (fieldNames.hasNext()) {
                String symbol = fieldNames.next();
                JsonNode predArray = root.get(symbol);

                if (predArray.isArray()) {
                    // Итерирај преку сите предвидување за симбол
                    for (int i = 0; i < predArray.size(); i++) {
                        JsonNode pred = predArray.get(i);

                        // Креирај LSTMPrediction
                        LSTMPrediction lstm = new LSTMPrediction();

                        // Основни полиња
                        lstm.setSymbol(symbol);

                        // Prediction date (timestamp од JSON или сега)
                        if (pred.has("timestamp")) {
                            try {
                                DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
                                lstm.setPredictionDate(LocalDateTime.parse(pred.get("timestamp").asText(), formatter));
                            } catch (Exception e) {
                                lstm.setPredictionDate(LocalDateTime.now());
                            }
                        } else {
                            lstm.setPredictionDate(LocalDateTime.now());
                        }

                        // Цени
                        if (pred.has("last_price")) {
                            lstm.setCurrentPrice(pred.get("last_price").asDouble());
                        }

                        if (pred.has("predicted_price_1d")) {
                            lstm.setPredictedPrice1D(pred.get("predicted_price_1d").asDouble());
                        }

                        if (pred.has("average_predicted_price")) {
                            lstm.setPredictedPrice7D(pred.get("average_predicted_price").asDouble());
                        }

                        // Метрики
                        if (pred.has("rmse")) {
                            lstm.setRmse(pred.get("rmse").asDouble());
                        } else {
                            lstm.setRmse(0.0);
                        }

                        if (pred.has("mape")) {
                            lstm.setMape(pred.get("mape").asDouble());
                        } else {
                            lstm.setMape(0.0);
                        }

                        if (pred.has("r2_score")) {
                            lstm.setRSquared(pred.get("r2_score").asDouble());
                        } else {
                            lstm.setRSquared(0.0);
                        }

                        if (pred.has("confidence")) {
                            lstm.setConfidenceScore(pred.get("confidence").asDouble());
                        } else {
                            lstm.setConfidenceScore(0.85);
                        }

                        // Предвидување JSON
                        if (pred.has("predictions")) {
                            lstm.setPredictionsJson(mapper.writeValueAsString(pred.get("predictions")));
                        }

                        // Trend
                        if (pred.has("trend")) {
                            lstm.setPredictionTrend(pred.get("trend").asText());
                        } else {
                            lstm.setPredictionTrend("UP");
                        }

                        // Lookback период
                        if (pred.has("lookback_period")) {
                            lstm.setLookbackPeriod(pred.get("lookback_period").asInt());
                        } else {
                            lstm.setLookbackPeriod(30);
                        }

                        predictions.add(lstm);
                        count++;

                        // Логирање
                        if (count % 5 == 0) {
                            System.out.print(".");
                        }
                    }
                }
            }

            // Запиши во база
            if (!predictions.isEmpty()) {
                repository.saveAll(predictions);
                System.out.println("\n\n✅ Успешно вчитани " + count + " LSTM предвидување");
                System.out.println("📊 По симболи:");

                // Приказ по симбол
                Map<String, Long> bySymbol = new HashMap<>();
                predictions.forEach(p ->
                        bySymbol.put(p.getSymbol(), bySymbol.getOrDefault(p.getSymbol(), 0L) + 1)
                );

                bySymbol.forEach((symbol, cnt) ->
                        System.out.println("   " + symbol + ": " + cnt + " предвидување")
                );
            } else {
                System.out.println("\n⚠️ Нема предвидување за вчитување во JSON датотеката");
            }

            System.out.println("════════════════════════════════════════════════════\n");

        } catch (Exception e) {
            System.out.println("❌ ГРЕШКА при вчитување: " + e.getMessage());
            e.printStackTrace();
            System.out.println("════════════════════════════════════════════════════\n");
        }
    }
}
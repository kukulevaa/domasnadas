package com.example.cryptofullstack.controller;

import com.example.cryptofullstack.service.LSTMPredictionService;
import com.example.cryptofullstack.service.SentimentAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    @Autowired
    private LSTMPredictionService lstmService;

    @Autowired
    private SentimentAnalysisService sentimentService;

    /**
     * Генерирај LSTM предвидување за даден симбол
     */
    @PostMapping("/lstm/{symbol}")
    public String generateLSTMPrediction(@PathVariable String symbol) {
        return lstmService.generateLSTMPrediction(symbol);
    }

    /**
     * Генерирај Sentiment анализа за даден симбол
     */
    @PostMapping("/sentiment/{symbol}")
    public String generateSentimentAnalysis(@PathVariable String symbol) {
        return sentimentService.generateSentimentAnalysis(symbol);
    }

    /**
     * Комбинирана анализа
     */
    @PostMapping("/combined/{symbol}")
    public String generateCombinedAnalysis(@PathVariable String symbol) {
        String lstm = lstmService.generateLSTMPrediction(symbol);
        String sentiment = sentimentService.generateSentimentAnalysis(symbol);

        return "LSTM: " + lstm + "\n" + "Sentiment: " + sentiment;
    }
}

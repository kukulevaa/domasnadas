package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.SentimentAnalysis;
import com.example.cryptofullstack.repository.SentimentAnalysisRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class SentimentAnalysisService {

    @Autowired
    private SentimentAnalysisRepository repository;

    public String generateSentimentAnalysis(String symbol) {
        try {
            // 1. Покрени Python скрипт
            ProcessBuilder pb = new ProcessBuilder("python", "sentiment_onchain_analysis.py", symbol);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                return "ERROR: Python script failed for " + symbol;
            }

            // 2. Вчитај JSON
            ObjectMapper mapper = new ObjectMapper();
            File jsonFile = new File("sentiment_onchain_analysis.json");

            if (!jsonFile.exists()) {
                return "ERROR: JSON file not found";
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = mapper.readValue(jsonFile, Map.class);

            if (!data.containsKey(symbol)) {
                return "ERROR: No data for " + symbol;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> sentData = (Map<String, Object>) data.get(symbol);

            @SuppressWarnings("unchecked")
            Map<String, Object> onChain = (Map<String, Object>) sentData.getOrDefault("on_chain", new java.util.HashMap<>());

            @SuppressWarnings("unchecked")
            Map<String, Object> sentiment = (Map<String, Object>) sentData.getOrDefault("sentiment", new java.util.HashMap<>());

            // 3. Запиши во база - ТОЧНИ SETTERS!
            SentimentAnalysis sentAnalysis = new SentimentAnalysis();
            sentAnalysis.setSymbol(symbol.toUpperCase());
            sentAnalysis.setAnalysisDate(LocalDateTime.now());

            // On-Chain метрики
            sentAnalysis.setMvrvRatio(((Number) onChain.getOrDefault("mvrv_ratio", 0.0)).doubleValue());
            sentAnalysis.setNvtRatio(((Number) onChain.getOrDefault("nvt_ratio", 0.0)).doubleValue());
            sentAnalysis.setActiveAddresses(((Number) onChain.getOrDefault("active_addresses", 0L)).longValue());
            sentAnalysis.setTransactionVolume(((Number) onChain.getOrDefault("transaction_volume", 0.0)).doubleValue());
            sentAnalysis.setExchangeInflow(((Number) onChain.getOrDefault("exchange_inflow", 0.0)).doubleValue());
            sentAnalysis.setExchangeOutflow(((Number) onChain.getOrDefault("exchange_outflow", 0.0)).doubleValue());
            sentAnalysis.setWhaleMovements(((Number) onChain.getOrDefault("whale_movements", 0)).intValue());
            sentAnalysis.setHashRate(((Number) onChain.getOrDefault("hash_rate", 0.0)).doubleValue());
            sentAnalysis.setTvl(((Number) onChain.getOrDefault("tvl", 0.0)).doubleValue());

            // Sentiment метрики
            sentAnalysis.setNewsArticlesAnalyzed(((Number) sentiment.getOrDefault("news_articles", 0)).intValue());
            sentAnalysis.setNewsSentiment((String) sentiment.getOrDefault("news_sentiment", "NEUTRAL"));
            sentAnalysis.setNewsSentimentScore(((Number) sentiment.getOrDefault("news_score", 0.0)).doubleValue());
            sentAnalysis.setTwitterSentiment((String) sentiment.getOrDefault("twitter_sentiment", "NEUTRAL"));
            sentAnalysis.setTwitterSentimentScore(((Number) sentiment.getOrDefault("twitter_score", 0.0)).doubleValue());

            // Укупен sentiment
            sentAnalysis.setOverallSentiment((String) sentData.getOrDefault("overall_sentiment", "NEUTRAL"));
            sentAnalysis.setOverallScore(((Number) sentData.getOrDefault("overall_score", 0.0)).doubleValue());

            repository.save(sentAnalysis);
            return "OK: Sentiment analysis for " + symbol + " saved";

        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public List<SentimentAnalysis> getLatestAnalyses(String symbol) {
        return repository.findBySymbol(symbol);
    }
}

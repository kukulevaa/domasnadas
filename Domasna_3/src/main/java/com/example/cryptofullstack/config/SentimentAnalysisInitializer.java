package com.example.cryptofullstack.config;

import com.example.cryptofullstack.model.SentimentAnalysis;
import com.example.cryptofullstack.repository.SentimentAnalysisRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class SentimentAnalysisInitializer implements ApplicationRunner {

    @Autowired
    private SentimentAnalysisRepository repository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        long existingCount = repository.count();

        if (existingCount > 0) {
            System.out.println("\n════════════════════════════════════════════════════");
            System.out.println("⚠️  SENTIMENT ANALYSIS - ВЕЌЕ ПОЛНА!");
            System.out.println("   Пронајдени " + existingCount + " записи");
            System.out.println("   Пропускање на полнење...");
            System.out.println("════════════════════════════════════════════════════\n");
            return;
        }

        System.out.println("\n════════════════════════════════════════════════════");
        System.out.println("🔄 SENTIMENT ANALYSIS - Вчитување");
        System.out.println("════════════════════════════════════════════════════");

        try {
            File jsonFile = new File("C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\sentiment_onchain_analysis.json");

            if (!jsonFile.exists()) {
                System.out.println("❌ JSON датотека не постои: " + jsonFile.getAbsolutePath());
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonFile);

            List<SentimentAnalysis> sentimentList = new ArrayList<>();
            Iterator<String> symbols = root.fieldNames();
            int count = 0;

            while (symbols.hasNext()) {
                String symbol = symbols.next();
                JsonNode data = root.get(symbol);

                SentimentAnalysis sentiment = new SentimentAnalysis();
                sentiment.setSymbol(symbol.toUpperCase());
                sentiment.setAnalysisDate(LocalDateTime.now());

                // On-Chain метрики
                if (data.has("on_chain")) {
                    JsonNode onChain = data.get("on_chain");
                    sentiment.setMvrvRatio(onChain.has("mvrv_ratio") ? onChain.get("mvrv_ratio").asDouble() : 0.0);
                    sentiment.setNvtRatio(onChain.has("nvt_ratio") ? onChain.get("nvt_ratio").asDouble() : 0.0);
                    sentiment.setActiveAddresses(onChain.has("active_addresses") ? onChain.get("active_addresses").asLong() : 0L);
                    sentiment.setTransactionVolume(onChain.has("transaction_volume") ? onChain.get("transaction_volume").asDouble() : 0.0);
                    sentiment.setExchangeInflow(onChain.has("exchange_inflow") ? onChain.get("exchange_inflow").asDouble() : 0.0);
                    sentiment.setExchangeOutflow(onChain.has("exchange_outflow") ? onChain.get("exchange_outflow").asDouble() : 0.0);
                    sentiment.setWhaleMovements(onChain.has("whale_movements") ? onChain.get("whale_movements").asInt() : 0);
                    sentiment.setHashRate(onChain.has("hash_rate") ? onChain.get("hash_rate").asDouble() : 0.0);
                    sentiment.setTvl(onChain.has("tvl") ? onChain.get("tvl").asDouble() : 0.0);
                }

                // Sentiment метрики
                if (data.has("sentiment")) {
                    JsonNode sentimentData = data.get("sentiment");
                    sentiment.setNewsArticlesAnalyzed(sentimentData.has("news_articles") ? sentimentData.get("news_articles").asInt() : 0);
                    sentiment.setNewsSentiment(sentimentData.has("news_sentiment") ? sentimentData.get("news_sentiment").asText() : "NEUTRAL");
                    sentiment.setNewsSentimentScore(sentimentData.has("news_score") ? sentimentData.get("news_score").asDouble() : 0.0);
                    sentiment.setTwitterSentiment(sentimentData.has("twitter_sentiment") ? sentimentData.get("twitter_sentiment").asText() : "NEUTRAL");
                    sentiment.setTwitterSentimentScore(sentimentData.has("twitter_score") ? sentimentData.get("twitter_score").asDouble() : 0.0);
                }

                // Укупен sentiment
                String overall = "NEUTRAL";
                double score = 0.0;

                if (sentiment.getNewsSentimentScore() != null && sentiment.getTwitterSentimentScore() != null) {
                    score = (sentiment.getNewsSentimentScore() + sentiment.getTwitterSentimentScore()) / 2.0;
                    if (score > 0.5) overall = "POSITIVE";
                    else if (score < -0.5) overall = "NEGATIVE";
                }

                sentiment.setOverallSentiment(overall);
                sentiment.setOverallScore(score);

                sentimentList.add(sentiment);
                count++;

                if (count % 10 == 0) {
                    System.out.print(".");
                }
            }

            repository.saveAll(sentimentList);
            System.out.println("\n✅ Успешно вчитана sentiment анализа за " + count + " симболи");
            System.out.println("════════════════════════════════════════════════════\n");

        } catch (Exception e) {
            System.out.println("❌ ГРЕШКА: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
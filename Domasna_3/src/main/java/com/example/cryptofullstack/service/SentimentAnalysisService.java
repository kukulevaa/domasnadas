package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SentimentAnalysisService {

    @Autowired
    private CryptoRecordRepository cryptoRecordRepository;

    /**
     * Преземи податоци за Sentiment анализа од crypto_records табела
     */
    public List<CryptoRecord> getDataForSentimentAnalysis(String symbol) {
        return cryptoRecordRepository.findBySymbol(symbol);
    }

    /**
     * Генерирај Sentiment и On-Chain анализа
     */
    public String generateSentimentAnalysis(String symbol) {
        List<CryptoRecord> records = getDataForSentimentAnalysis(symbol);

        if (records.isEmpty()) {
            return "Нема податоци за " + symbol;
        }

        // Позови го Python Sentiment скриптот
        return callPythonSentimentModel(symbol, records);
    }

    /**
     * Повика на Python Sentiment модел
     */
    private String callPythonSentimentModel(String symbol, List<CryptoRecord> records) {
        try {
            ProcessBuilder pb = new ProcessBuilder("python", "sentiment_onchain_analysis.py", symbol);
            Process process = pb.start();

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                return "Sentiment анализа успешна за " + symbol;
            } else {
                return "Грешка при Sentiment анализа";
            }
        } catch (Exception e) {
            return "Исклучок: " + e.getMessage();
        }
    }
}

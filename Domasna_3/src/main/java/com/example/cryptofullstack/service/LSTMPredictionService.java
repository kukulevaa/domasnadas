package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class LSTMPredictionService {

    @Autowired
    private CryptoRecordRepository cryptoRecordRepository;

    /**
     * Преземи податоци за LSTM анализа од crypto_records табела
     */
    public List<CryptoRecord> getDataForLSTMAnalysis(String symbol) {
        return cryptoRecordRepository.findBySymbol(symbol);
    }

    /**
     * Генерирај LSTM предвидување базирано на постоечките податоци
     */
    public String generateLSTMPrediction(String symbol) {
        List<CryptoRecord> records = getDataForLSTMAnalysis(symbol);

        if (records.isEmpty()) {
            return "Нема податоци за " + symbol;
        }

        // Позови го Python LSTM скриптот
        return callPythonLSTMModel(symbol, records);
    }

    /**
     * Повика на Python LSTM модел
     */
    private String callPythonLSTMModel(String symbol, List<CryptoRecord> records) {
        try {
            // Излезот од Python скриптот
            ProcessBuilder pb = new ProcessBuilder("python", "lstm_model.py", symbol);
            Process process = pb.start();

            // Чекај го процесот
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                return "LSTM предвидување успешно за " + symbol;
            } else {
                return "Грешка при LSTM предвидување";
            }
        } catch (Exception e) {
            return "Исклучок: " + e.getMessage();
        }
    }
}

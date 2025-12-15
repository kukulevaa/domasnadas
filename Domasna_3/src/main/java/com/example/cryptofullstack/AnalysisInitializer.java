package com.example.cryptofullstack;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.model.TechnicalIndicator;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import com.example.cryptofullstack.repository.TechnicalIndicatorRepository;
import com.example.cryptofullstack.service.TechnicalAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AnalysisInitializer implements ApplicationRunner {

    @Autowired
    private TechnicalAnalysisService technicalAnalysisService;

    @Autowired
    private CryptoRecordRepository cryptoRecordRepository;

    @Autowired
    private TechnicalIndicatorRepository technicalIndicatorRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("АВТОМАТСКО ПОЛНЕЊЕ НА ИНДИКАТОРИ (ДИНАМИЧКИ)");
        System.out.println("═══════════════════════════════════════════════════════");

        try {
            // Дали има CRYPTO_RECORD?
            System.out.println("📚 Вчитување на сите валути од CRYPTO_RECORD...");
            List<CryptoRecord> allRecords = cryptoRecordRepository.findAll();

            if (allRecords.isEmpty()) {
                System.out.println("Нема записи во CRYPTO_RECORD!");
                System.out.println("═══════════════════════════════════════════════════════\n");
                return;
            }

            System.out.println("Пронајдени " + allRecords.size() + " записи во CRYPTO_RECORD");

            // ПРОВЕРКА 2: Дали индикаторите се веќе полни?
            long existingIndicators = technicalIndicatorRepository.count();

            if (existingIndicators > 0) {
                System.out.println("\nИНДИКАТОРИТЕ СЕ ВЕЌЕ ПОЛНИ!");
                System.out.println("   Пронајдени " + existingIndicators + " индикатори");
                System.out.println("   Пропускање на анализа...");
                System.out.println("═══════════════════════════════════════════════════════");
                System.out.println("ИНИЦИЈАЛИЗАЦИЈА ЗАВРШЕНА (без полнење)");
                System.out.println("═══════════════════════════════════════════════════════\n");
                return;  // ← ИЗЛЕЗ, НЕ АНАЛИЗИРАЈ ПОВТОРНО!
            }

            // Извлеци уникатни симболи
            Set<String> symbols = allRecords.stream()
                    .map(CryptoRecord::getSymbol)
                    .collect(Collectors.toSet());

            System.out.println("Пронајдени " + symbols.size() + " симболи: " + symbols);
            System.out.println("═══════════════════════════════════════════════════════");

            // Вчитај индикатори за секој симбол
            System.out.println("Полнење на индикатори...\n");

            for (String symbol : symbols) {
                System.out.println("▶ " + symbol + "...");
                try {
                    technicalAnalysisService.analyzeSymbolAllTimeframes(symbol);
                    System.out.println(symbol + " завршен\n");
                } catch (Exception e) {
                    System.err.println("Грешка за " + symbol + ": " + e.getMessage() + "\n");
                }
            }

            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println("УСПЕШНО! Сите индикатори вчитани!");
            System.out.println("   Вкупно симболи: " + symbols.size());
            System.out.println("   Индикатори по симбол: 90 (30 × 3 timeframes)");
            System.out.println("   Вкупно индикатори: " + (symbols.size() * 90));
            System.out.println("═══════════════════════════════════════════════════════\n");

        } catch (Exception e) {
            System.err.println("\nГРЕШКА ПРИ ПОЛНЕЊЕ: " + e.getMessage());
            System.err.println("═══════════════════════════════════════════════════════\n");
            e.printStackTrace();
        }
    }
}

package com.example.cryptofullstack.config;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import com.example.cryptofullstack.util.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class H2DataInitializer implements ApplicationRunner {

    @Autowired
    private CryptoRecordRepository cryptoRecordRepository;

    @Autowired
    private CsvReader csvReader;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("\n========================================");
        System.out.println(" ПОЧЕТОК НА ВЧИТУВАЊЕ НА ПОДАТОЦИ");
        System.out.println("========================================\n");

        try {
            // ПРОВЕРКА: Дали базата е веќе полна?
            long existingRecords = cryptoRecordRepository.count();

            if (existingRecords > 0) {
                System.out.println("БАЗАТА Е ВЕЌЕ ПОЛНА!");
                System.out.println("   Пронајдени " + existingRecords + " записи");
                System.out.println("   Пропускање на полнење...\n");
                System.out.println("========================================");
                System.out.println("ИНИЦИЈАЛИЗАЦИЈА ЗАВРШЕНА");
                System.out.println("========================================\n");
                return;  // ← ИЗЛЕЗ, НЕ ПОЛНИ ПОВТОРНО!
            }

            System.out.println(" Вчитување на CSV датотека...");

            // Вчитај CSV датотека
            List<CryptoRecord> records = csvReader.readCsvFile(
                    "C:\\Users\\Matea\\IdeaProjects\\crypto-fullstack\\end_results.csv"
            );

            if (records != null && !records.isEmpty()) {
                System.out.println(" Пронајдени " + records.size() + " записи");
                System.out.println("Внесување во базата...");

                // Сохрани ги записите во БД
                for (CryptoRecord record : records) {
                    cryptoRecordRepository.save(record);
                }

                System.out.println("Успешно вчитани " + records.size() + " записи");
                System.out.println("\n========================================");
                System.out.println("УСПЕШНО ВЧИТУВАЊЕ НА ПОДАТОЦИ");
                System.out.println("========================================\n");
            } else {
                System.out.println(" Нема податоци за вчитување");
            }
        } catch (Exception e) {
            System.out.println("\n========================================");
            System.out.println(" ГРЕШКА ПРИ ВЧИТУВАЊЕ");
            System.out.println("Порака: " + e.getMessage());
            System.out.println("========================================\n");
            e.printStackTrace();
        }
    }
}

package com.example.cryptofullstack;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import com.example.cryptofullstack.util.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private CsvReader csvReader;

    @Autowired
    private CryptoRecordRepository repository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("АВТОМАТСКО ПОЛНЕЊЕ НА ТАБЕЛА ОД CSV");
        System.out.println("═══════════════════════════════════════════════════════");

        try {
            // Патека до CSV датотеката
            String csvPath = "C:\\Users\\Matea\\IdeaProjects\\crypto-fullstack\\end_results.csv";

            // Провера дали датотеката постои
            if (!csvReader.csvFileExists(csvPath)) {
                System.out.println("CSV датотеката не постои на: " + csvPath);
                System.out.println("   Молим контролирајте го патото!");
                return;
            }

            System.out.println("CSV датотеката пронајдена");

            // Провера дали табелата веќе има записи
            long existingRecords = repository.count();

            if (existingRecords > 0) {
                System.out.println("Табелата веќе има " + existingRecords + " записи");
                System.out.println("   Пропускање на полнење за избегување дуплирани записи");
                System.out.println("═══════════════════════════════════════════════════════");
                return;
            }

            // Читање од CSV
            System.out.println("Читање на CSV датотека...");
            List<CryptoRecord> records = csvReader.readCsvFile(csvPath);

            if (records.isEmpty()) {
                System.out.println("Нема валидни записи во CSV датотеката!");
                System.out.println("═══════════════════════════════════════════════════════");
                return;
            }

            System.out.println("Пронајдени " + records.size() + " записи");

            // Внесување во база
            System.out.println("Внесување на записи во H2 база...");
            List<CryptoRecord> savedRecords = repository.saveAll(records);

            System.out.println("УСПЕШНО ВНЕСЕНИ " + savedRecords.size() + " записи!");

            // Статистика по симбол
            List<String> symbols = repository.findAll().stream()
                    .map(CryptoRecord::getSymbol)
                    .distinct()
                    .toList();

            System.out.println("Симболи: " + String.join(", ", symbols));
            System.out.println("═══════════════════════════════════════════════════════");

        } catch (IOException e) {
            System.err.println("Грешка при полнење на CSV: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Непредвидена грешка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

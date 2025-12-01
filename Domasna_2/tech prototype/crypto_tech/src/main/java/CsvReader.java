package com.example.cryptofullstack.util;

import com.example.cryptofullstack.model.CryptoRecord;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvReader {

    /**
     * Чита CSV датотека и враќа листа од CryptoRecord објекти
     */
    public List<CryptoRecord> readCsvFile(String filePath) throws IOException {
        List<CryptoRecord> records = new ArrayList<>();


        String expandedPath = filePath.replace("~", System.getProperty("user.home"));

        try (BufferedReader br = new BufferedReader(new FileReader(expandedPath))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                // Preskoči го header редот
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // Парсирај CSV редот
                CryptoRecord record = parseCsvLine(line);
                if (record != null) {
                    records.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Грешка при читање на CSV: " + e.getMessage());
            throw e;
        }

        return records;
    }

    /**
     * Format: symbol,date,open,high,low,close,volume
     */
    private CryptoRecord parseCsvLine(String line) {
        try {
            String[] parts = line.split(",");

            if (parts.length < 7) {
                return null;
            }

            CryptoRecord record = new CryptoRecord();
            record.setSymbol(parts[0].trim());
            record.setDate(parts[1].trim());
            record.setOpen(Double.parseDouble(parts[2].trim()));
            record.setHigh(Double.parseDouble(parts[3].trim()));
            record.setLow(Double.parseDouble(parts[4].trim()));
            record.setClose(Double.parseDouble(parts[5].trim()));
            record.setVolume(Double.parseDouble(parts[6].trim()));

            return record;
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.err.println("Грешка при парсирање на редот: " + line);
            return null;
        }
    }

    /**
     * Проверка дали CSV датотека постои
     */
    public boolean csvFileExists(String filePath) {
        String expandedPath = filePath.replace("~", System.getProperty("user.home"));
        return Files.exists(Paths.get(expandedPath));
    }
}
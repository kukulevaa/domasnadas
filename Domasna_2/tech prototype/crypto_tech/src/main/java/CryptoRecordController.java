package com.example.cryptofullstack.controller;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.service.CryptoRecordService;
import com.example.cryptofullstack.util.CsvReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = {"http://localhost:8000", "http://localhost:3000"})
public class CryptoRecordController {

    @Autowired
    private CryptoRecordService service;

    @Autowired
    private CsvReader csvReader;

    @GetMapping
    public List<CryptoRecord> getAllRecords() {
        return service.getAllRecords();
    }

    @GetMapping("/symbol/{symbol}")
    public List<CryptoRecord> getBySymbol(@PathVariable String symbol) {
        return service.getBySymbol(symbol);
    }

    @GetMapping("/{id}")
    public CryptoRecord getById(@PathVariable Long id) {
        return service.getById(id).orElse(null);
    }

    @PostMapping("/save")
    public CryptoRecord saveRecord(@RequestBody CryptoRecord record) {
        return service.save(record);
    }

    @GetMapping("/symbols/all")
    public List<String> getAllSymbols() {
        return service.getAllSymbols();
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "Record deleted with id: " + id;
    }

    @PutMapping("/{id}")
    public CryptoRecord update(@PathVariable Long id, @RequestBody CryptoRecord recordDetails) {
        CryptoRecord record = service.getById(id).orElse(null);
        if (record != null) {
            record.setSymbol(recordDetails.getSymbol());
            record.setDate(recordDetails.getDate());
            record.setOpen(recordDetails.getOpen());
            record.setHigh(recordDetails.getHigh());
            record.setLow(recordDetails.getLow());
            record.setClose(recordDetails.getClose());
            record.setVolume(recordDetails.getVolume());
            return service.save(record);
        }
        return null;
    }


    @PostMapping("/refresh-from-csv")
    public Map<String, String> refreshFromCsv() {
        try {
            String csvPath = "~/crypto-fullstack/end_results.csv";

            // Проверка дали датотеката постои
            if (!csvReader.csvFileExists(csvPath)) {
                return Map.of("status", "error", "message", "CSV датотеката не постои");
            }

            // Избриши ги старите записи
            service.deleteAllRecords();
            System.out.println("🗑️  Избришани сите записи");

            // Читај нови записи од CSV
            List<CryptoRecord> records = csvReader.readCsvFile(csvPath);

            if (records.isEmpty()) {
                return Map.of("status", "error", "message", "Нема валидни записи во CSV");
            }

            // Внеси нови записи
            List<CryptoRecord> savedRecords = service.repository.saveAll(records);

            return Map.of(
                    "status", "success",
                    "message", "Табелата е успешно рефрешована",
                    "recordsLoaded", String.valueOf(savedRecords.size())
            );

        } catch (IOException e) {
            return Map.of("status", "error", "message", "Грешка: " + e.getMessage());
        }
    }


    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        long count = service.getRecordCount();
        List<String> symbols = service.getAllSymbols();

        return Map.of(
                "totalRecords", count,
                "symbols", symbols,
                "symbolsCount", symbols.size()
        );
    }
}

package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CryptoRecordService {

    @Autowired
    public CryptoRecordRepository repository;

    public List<CryptoRecord> getAllRecords() {
        return repository.findAll();
    }

    public List<CryptoRecord> getBySymbol(String symbol) {
        return repository.findBySymbol(symbol);
    }

    public Optional<CryptoRecord> getById(Long id) {
        return repository.findById(id);
    }

    public CryptoRecord save(CryptoRecord record) {
        return repository.save(record);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<String> getAllSymbols() {
        List<CryptoRecord> all = repository.findAll();
        return all.stream()
                .map(CryptoRecord::getSymbol)
                .distinct()
                .sorted()
                .toList();
    }


    public void deleteAllRecords() {
        repository.deleteAll();
    }


    public long getRecordCount() {
        return repository.count();
    }
}

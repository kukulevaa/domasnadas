package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.CryptoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CryptoRecordRepository extends JpaRepository<CryptoRecord, Long> {

    List<CryptoRecord> findBySymbol(String symbol);

    List<CryptoRecord> findByDate(String date);


    List<CryptoRecord> findBySymbolAndDate(String symbol, String date);
}

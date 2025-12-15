package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.TechnicalIndicator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TechnicalIndicatorRepository extends JpaRepository<TechnicalIndicator, Long> {
    List<TechnicalIndicator> findBySymbol(String symbol);
    List<TechnicalIndicator> findBySymbolAndTimeframe(String symbol, String timeframe);
    List<TechnicalIndicator> findBySymbolAndTimeframeOrderByDateDesc(String symbol, String timeframe);
}
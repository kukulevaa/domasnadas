package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.SentimentAnalysis;  // ←換model
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SentimentAnalysisRepository extends JpaRepository<SentimentAnalysis, Long> {
    List<SentimentAnalysis> findBySymbol(String symbol);
    Optional<SentimentAnalysis> findFirstBySymbolOrderByAnalysisDateDesc(String symbol);
}

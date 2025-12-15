package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.SentimentAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SentimentAnalysisRepository extends JpaRepository<SentimentAnalysis, Long> {
    
    // Преземи ја најновата анализа за симбол
    Optional<SentimentAnalysis> findFirstBySymbolOrderByAnalysisDateDesc(String symbol);
    
    // Преземи ги сите анализи за симбол
    List<SentimentAnalysis> findBySymbolOrderByAnalysisDateDesc(String symbol);
    
    // Преземи ги анализите по препорука
    List<SentimentAnalysis> findByRecommendationOrderByConfidenceScoreDesc(String recommendation);
    
    // Преземи ги анализите со висока доверливост
    List<SentimentAnalysis> findByConfidenceScoreGreaterThanOrderByAnalysisDateDesc(Double confidence);
    
    // Преземи ги анализите по временски период
    List<SentimentAnalysis> findBySymbolAndAnalysisDateBetweenOrderByAnalysisDateDesc(
        String symbol,
        LocalDateTime startDate,
        LocalDateTime endDate
    );
    
    // Преземи ги анализите со специфична новинска сентимент
    List<SentimentAnalysis> findByNewsSentimentOrderByAnalysisDateDesc(String sentiment);
    
    // Преземи ги симболите со whale accumulation
    List<SentimentAnalysis> findByWhaleMovementTrendOrderByAnalysisDateDesc(String trend);
}

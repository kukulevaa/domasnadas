package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.LSTMPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LSTMPredictionRepository extends JpaRepository<LSTMPrediction, Long> {
    
    // Преземи ги најновите предвидување за симбол
    Optional<LSTMPrediction> findFirstBySymbolOrderByPredictionDateDesc(String symbol);
    
    // Преземи ги сите предвидување за симбол
    List<LSTMPrediction> findBySymbolOrderByPredictionDateDesc(String symbol);
    
    // Преземи ги предвидување по временски период
    List<LSTMPrediction> findBySymbolAndPredictionDateBetweenOrderByPredictionDateDesc(
        String symbol, 
        LocalDateTime startDate, 
        LocalDateTime endDate
    );
    
    // Преземи ги предвидување по тренд
    List<LSTMPrediction> findByPredictionTrendOrderByConfidenceDesc(String trend);
    
    // Преземи ги предвидување со висока точност
    List<LSTMPrediction> findByR2ScoreGreaterThanOrderByPredictionDateDesc(Double r2Score);
    
    // Преземи ги сите симболи што имаат предвидување
    List<String> findDistinctSymbolByOrderBySymbol();
}

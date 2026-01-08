package com.example.lstmpredictionservice.repository;

import com.example.lstmpredictionservice.model.LSTMPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LstmPredictionRepository extends JpaRepository<LSTMPrediction, Long> {

    List<LSTMPrediction> findBySymbol(String symbol);

    Optional<LSTMPrediction> findFirstBySymbolOrderByPredictionDateDesc(String symbol);

    Long countBySymbol(String symbol);

    @Query("SELECT l FROM LSTMPrediction l WHERE l.symbol = :symbol ORDER BY l.predictionDate DESC LIMIT 10")
    List<LSTMPrediction> findLatestPredictions(@Param("symbol") String symbol);
}

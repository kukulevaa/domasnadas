package com.example.cryptofullstack.repository;

import com.example.cryptofullstack.model.LSTMPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LstmPredictionRepository extends JpaRepository<LSTMPrediction, Long> {
    List<LSTMPrediction> findBySymbol(String symbol);
    Optional<LSTMPrediction> findFirstBySymbolOrderByPredictionDateDesc(String symbol);
}

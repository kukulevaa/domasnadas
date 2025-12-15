package com.example.cryptofullstack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "lstm_predictions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LSTMPrediction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false)
    private LocalDateTime predictionDate;
    
    @Column(columnDefinition = "DOUBLE")
    private Double currentPrice;
    
    @Column(columnDefinition = "DOUBLE")
    private Double predictedPrice7d;
    
    @Column(columnDefinition = "DOUBLE")
    private Double priceChangeDays7;
    
    @Column(columnDefinition = "DOUBLE")
    private Double rmse;
    
    @Column(columnDefinition = "DOUBLE")
    private Double mape;
    
    @Column(columnDefinition = "DOUBLE")
    private Double r2Score;
    
    @Column(columnDefinition = "LONGTEXT")
    private String predictionsJson; // Сериализирани предвидување за секој ден
    
    @Column(columnDefinition = "VARCHAR(50)")
    private String predictionTrend; // UP, DOWN, NEUTRAL
    
    @Column(columnDefinition = "DOUBLE")
    private Double confidence;
    
    @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;
    
    @Column(columnDefinition = "TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;
}

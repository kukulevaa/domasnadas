package com.example.cryptofullstack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "sentiment_analysis")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SentimentAnalysis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false)
    private LocalDateTime analysisDate;
    
    // News sentiment
    @Column(columnDefinition = "DOUBLE")
    private Double newsSentimentScore; // -1 до 1
    
    @Column(columnDefinition = "VARCHAR(20)")
    private String newsSentiment; // POSITIVE, NEGATIVE, NEUTRAL
    
    @Column(columnDefinition = "INT")
    private Integer newsArticlesAnalyzed;
    
    // Twitter sentiment
    @Column(columnDefinition = "DOUBLE")
    private Double twitterSentimentScore;
    
    @Column(columnDefinition = "VARCHAR(20)")
    private String twitterSentiment;
    
    @Column(columnDefinition = "INT")
    private Integer twitterBullishCount;
    
    @Column(columnDefinition = "INT")
    private Integer twitterBearishCount;
    
    @Column(columnDefinition = "DOUBLE")
    private Double twitterBullishRatio;
    
    // On-Chain метрики
    @Column(columnDefinition = "INT")
    private Integer activeAddresses;
    
    @Column(columnDefinition = "DOUBLE")
    private Double transactionVolume;
    
    @Column(columnDefinition = "DOUBLE")
    private Double exchangeNetFlow;
    
    @Column(columnDefinition = "VARCHAR(20)")
    private String whaleMovementTrend; // ACCUMULATING, DISTRIBUTING
    
    @Column(columnDefinition = "INT")
    private Integer whaleCount24h;
    
    @Column(columnDefinition = "DOUBLE")
    private Double nvtRatio;
    
    @Column(columnDefinition = "DOUBLE")
    private Double mvrvRatio;
    
    // Комбинирани сигнали
    @Column(columnDefinition = "VARCHAR(50)")
    private String recommendation; // STRONG_BUY, BUY, HOLD, SELL, STRONG_SELL
    
    @Column(columnDefinition = "DOUBLE")
    private Double confidenceScore; // 0 до 1
    
    @Column(columnDefinition = "INT")
    private Integer signalCount;
    
    @Column(columnDefinition = "LONGTEXT")
    private String signalsJson; // Детални сигнали
    
    @Column(columnDefinition = "LONGTEXT")
    private String rawDataJson; // Сите сирови податоци
    
    @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;
}

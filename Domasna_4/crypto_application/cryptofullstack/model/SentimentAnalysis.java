package com.example.cryptofullstack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "SENTIMENT_ANALYSIS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SentimentAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "SYMBOL", nullable = false)
    private String symbol;

    @Column(name = "ANALYSIS_DATE")
    private LocalDateTime analysisDate;

    // On-Chain метрики
    @Column(name = "MVRV_RATIO", columnDefinition = "DOUBLE")
    private Double mvrvRatio;

    @Column(name = "NVT_RATIO", columnDefinition = "DOUBLE")
    private Double nvtRatio;

    @Column(name = "ACTIVE_ADDRESSES")
    private Long activeAddresses;

    @Column(name = "TRANSACTION_VOLUME", columnDefinition = "DOUBLE")
    private Double transactionVolume;

    @Column(name = "EXCHANGE_INFLOW", columnDefinition = "DOUBLE")
    private Double exchangeInflow;

    @Column(name = "EXCHANGE_OUTFLOW", columnDefinition = "DOUBLE")
    private Double exchangeOutflow;

    @Column(name = "WHALE_MOVEMENTS")
    private Integer whaleMovements;

    @Column(name = "HASH_RATE", columnDefinition = "DOUBLE")
    private Double hashRate;

    @Column(name = "TVL", columnDefinition = "DOUBLE")
    private Double tvl;

    // Sentiment метрики
    @Column(name = "NEWS_ARTICLES_ANALYZED")
    private Integer newsArticlesAnalyzed;

    @Column(name = "NEWS_SENTIMENT", columnDefinition = "VARCHAR(50)")
    private String newsSentiment;

    @Column(name = "NEWS_SENTIMENT_SCORE", columnDefinition = "DOUBLE")
    private Double newsSentimentScore;

    @Column(name = "TWITTER_SENTIMENT", columnDefinition = "VARCHAR(50)")
    private String twitterSentiment;

    @Column(name = "TWITTER_SENTIMENT_SCORE", columnDefinition = "DOUBLE")
    private Double twitterSentimentScore;

    // Overall sentiment
    @Column(name = "OVERALL_SENTIMENT", columnDefinition = "VARCHAR(50)")
    private String overallSentiment;

    @Column(name = "OVERALL_SCORE", columnDefinition = "DOUBLE")
    private Double overallScore;
}

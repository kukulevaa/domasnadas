package com.example.cryptofullstack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * LSTMPrediction Entity
 * Модел за LSTM предвидување на цени
 * Табела: LSTM_PREDICTIONS
 *
 * Полиња:
 * - Основни: id, symbol, predictionDate
 * - Цени: currentPrice, predictedPrice1D, predictedPrice7D
 * - Метрики: rmse, mape, rSquared, confidenceScore
 * - Резултати: predictionsJson, predictionTrend
 * - Конфигурација: lookbackPeriod
 */
@Entity
@Table(name = "LSTM_PREDICTIONS", indexes = {
        @Index(name = "idx_symbol", columnList = "SYMBOL"),
        @Index(name = "idx_date", columnList = "PREDICTION_DATE"),
        @Index(name = "idx_symbol_date", columnList = "SYMBOL, PREDICTION_DATE")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LSTMPrediction {

    // ===== PRIMARY KEY =====
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    // ===== ОСНОВНИ ПОЛИЊА =====

    /**
     * Симбол на крипто валута
     * Примери: BTC, ETH, XRP, BNB, итн.
     */
    @Column(name = "SYMBOL", nullable = false, length = 20)
    private String symbol;

    /**
     * Датум и време на предвидување
     * Кога е генериран LSTM моделот
     */
    @Column(name = "PREDICTION_DATE")
    private LocalDateTime predictionDate;

    // ===== ЦЕНИ =====

    /**
     * Тренутна цена (последна позната цена)
     * Преземено од JSON: last_price
     */
    @Column(name = "CURRENT_PRICE", columnDefinition = "DOUBLE")
    private Double currentPrice;

    /**
     * Предвидена цена за 1 ден
     * Преземено од JSON: predicted_price_1d
     */
    @Column(name = "PREDICTED_PRICE_1D", columnDefinition = "DOUBLE")
    private Double predictedPrice1D;

    /**
     * Просечна предвидена цена за 7 денови
     * Преземено од JSON: average_predicted_price
     */
    @Column(name = "PREDICTED_PRICE_7D", columnDefinition = "DOUBLE")
    private Double predictedPrice7D;

    // ===== МЕТРИКИ НА ЕВАЛУАЦИЈА =====

    /**
     * RMSE - Root Mean Squared Error
     * Мерка за просечна грешка
     * Во исти единици како цената
     * Преземено од JSON: rmse
     */
    @Column(name = "RMSE", columnDefinition = "DOUBLE")
    private Double rmse;

    /**
     * MAPE - Mean Absolute Percentage Error
     * Просечна апсолутна процентна грешка
     * Опсег: 0-1 (или 0-100%)
     * Преземено од JSON: mape
     */
    @Column(name = "MAPE", columnDefinition = "DOUBLE")
    private Double mape;

    /**
     * R² - R-squared (коефициент на детерминација)
     * Показува колку варијанса е објаснена од моделот
     * Опсег: 0-1 (поблиску до 1, толку подобро)
     * Преземено од JSON: r2_score
     */
    @Column(name = "R_SQUARED", columnDefinition = "DOUBLE")
    private Double rSquared;

    /**
     * Confidence Score
     * Веќеност на предвидување
     * Калкулирано како: 1 - MAPE
     * Опсег: 0-1
     * Преземено од JSON: confidence
     */
    @Column(name = "CONFIDENCE_SCORE", columnDefinition = "DOUBLE")
    private Double confidenceScore;

    // ===== РЕЗУЛТАТИ =====

    /**
     * JSON со сите 7 дневни предвидување
     * Формат: [45850.75, 45950.00, 46100.25, ...]
     * Преземено од JSON: predictions
     */
    @Column(name = "PREDICTIONS_JSON", columnDefinition = "LONGTEXT")
    private String predictionsJson;

    /**
     * Тренд на цена
     * UP: цена расте во наредните 7 денови
     * DOWN: цена паѓа во наредните 7 денови
     * Преземено од JSON: trend
     */
    @Column(name = "PREDICTION_TREND", columnDefinition = "VARCHAR(50)")
    private String predictionTrend;

    // ===== КОНФИГУРАЦИЈА =====

    /**
     * Lookback период
     * Број на денови историја користена за тренирање
     * Типично: 30 денови
     * Преземено од JSON: lookback_period
     */
    @Column(name = "LOOKBACK_PERIOD")
    private Integer lookbackPeriod;

    // ===== KONSTRUKTORI =====

    /**
     * Конструктор со сите полиња
     */
    public LSTMPrediction(
            String symbol,
            LocalDateTime predictionDate,
            Double currentPrice,
            Double predictedPrice1D,
            Double predictedPrice7D,
            Double rmse,
            Double mape,
            Double rSquared,
            Double confidenceScore,
            String predictionsJson,
            String predictionTrend,
            Integer lookbackPeriod) {
        this.symbol = symbol;
        this.predictionDate = predictionDate;
        this.currentPrice = currentPrice;
        this.predictedPrice1D = predictedPrice1D;
        this.predictedPrice7D = predictedPrice7D;
        this.rmse = rmse;
        this.mape = mape;
        this.rSquared = rSquared;
        this.confidenceScore = confidenceScore;
        this.predictionsJson = predictionsJson;
        this.predictionTrend = predictionTrend;
        this.lookbackPeriod = lookbackPeriod;
    }

    // ===== HELPER МЕТОДИ =====

    /**
     * Калкулирај разлика во цена (1D)
     */
    public Double getPriceDifference1D() {
        if (currentPrice == null || predictedPrice1D == null) return 0.0;
        return predictedPrice1D - currentPrice;
    }

    /**
     * Калкулирај процентна разлика (1D)
     */
    public Double getPricePercentageDifference1D() {
        if (currentPrice == null || currentPrice == 0.0) return 0.0;
        return (getPriceDifference1D() / currentPrice) * 100;
    }

    /**
     * Калкулирај просечна разлика (7D)
     */
    public Double getAveragePriceDifference7D() {
        if (currentPrice == null || predictedPrice7D == null) return 0.0;
        return predictedPrice7D - currentPrice;
    }

    /**
     * Калкулирај просечна процентна разлика (7D)
     */
    public Double getAveragePricePercentageDifference7D() {
        if (currentPrice == null || currentPrice == 0.0) return 0.0;
        return (getAveragePriceDifference7D() / currentPrice) * 100;
    }

    /**
     * Провери дали е веќество предвидување (confidence > 80%)
     */
    public Boolean isHighConfidence() {
        return confidenceScore != null && confidenceScore > 0.8;
    }

    /**
     * Провери дали RMSE е добар (< 500)
     */
    public Boolean isLowError() {
        return rmse != null && rmse < 500.0;
    }

    /**
     * Провери дали R² е добар (> 0.80)
     */
    public Boolean isGoodFit() {
        return rSquared != null && rSquared > 0.80;
    }

    /**
     * Земи детаљи за квалитетот на моделот
     */
    public Map<String, Object> getQualityMetrics() {
        return Map.of(
                "rmse", rmse,
                "mape", String.format("%.2f%%", mape != null ? mape * 100 : 0),
                "r2Score", String.format("%.4f", rSquared != null ? rSquared : 0),
                "confidence", String.format("%.2f%%", confidenceScore != null ? confidenceScore * 100 : 0),
                "isHighConfidence", isHighConfidence(),
                "isLowError", isLowError(),
                "isGoodFit", isGoodFit()
        );
    }

    /**
     * Земи детаљи за предвидување
     */
    public Map<String, Object> getPredictionDetails() {
        return Map.of(
                "symbol", symbol,
                "currentPrice", currentPrice,
                "predictedPrice1D", predictedPrice1D,
                "predictedPrice7D", predictedPrice7D,
                "priceDifference1D", getPriceDifference1D(),
                "pricePercentageDifference1D", String.format("%.2f%%", getPricePercentageDifference1D()),
                "averagePriceDifference7D", getAveragePriceDifference7D(),
                "averagePricePercentageDifference7D", String.format("%.2f%%", getAveragePricePercentageDifference7D()),
                "trend", predictionTrend,
                "lookbackPeriod", lookbackPeriod
        );
    }

    // ===== EQUALS & HASHCODE =====

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LSTMPrediction that = (LSTMPrediction) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(symbol, that.symbol) &&
                Objects.equals(predictionDate, that.predictionDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, symbol, predictionDate);
    }

    // ===== TO_STRING =====

    @Override
    public String toString() {
        return "LSTMPrediction{" +
                "id=" + id +
                ", symbol='" + symbol + '\'' +
                ", predictionDate=" + predictionDate +
                ", currentPrice=" + currentPrice +
                ", predictedPrice1D=" + predictedPrice1D +
                ", predictedPrice7D=" + predictedPrice7D +
                ", rmse=" + rmse +
                ", mape=" + mape +
                ", rSquared=" + rSquared +
                ", confidenceScore=" + confidenceScore +
                ", trend='" + predictionTrend + '\'' +
                ", lookbackPeriod=" + lookbackPeriod +
                '}';
    }
}
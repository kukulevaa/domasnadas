package com.example.lstmpredictionservice.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Objects;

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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SYMBOL", nullable = false, length = 20)
    private String symbol;

    @Column(name = "PREDICTION_DATE")
    private LocalDateTime predictionDate;

    // ЦЕНИ
    @Column(name = "CURRENT_PRICE", columnDefinition = "DOUBLE")
    private Double currentPrice;

    @Column(name = "PREDICTED_PRICE_1D", columnDefinition = "DOUBLE")
    private Double predictedPrice1D;

    @Column(name = "PREDICTED_PRICE_7D", columnDefinition = "DOUBLE")
    private Double predictedPrice7D;

    // МЕТРИКИ
    @Column(name = "RMSE", columnDefinition = "DOUBLE")
    private Double rmse;

    @Column(name = "MAPE", columnDefinition = "DOUBLE")
    private Double mape;

    @Column(name = "R_SQUARED", columnDefinition = "DOUBLE")
    private Double rSquared;

    @Column(name = "CONFIDENCE_SCORE", columnDefinition = "DOUBLE")
    private Double confidenceScore;

    // РЕЗУЛТАТИ
    @Column(name = "PREDICTIONS_JSON", columnDefinition = "LONGTEXT")
    private String predictionsJson;

    @Column(name = "PREDICTION_TREND", columnDefinition = "VARCHAR(50)")
    private String predictionTrend;

    @Column(name = "LOOKBACK_PERIOD")
    private Integer lookbackPeriod;

    // HELPER МЕТОДИ
    public Double getPriceDifference1D() {
        if (currentPrice == null || predictedPrice1D == null) return 0.0;
        return predictedPrice1D - currentPrice;
    }

    public Double getPricePercentageDifference1D() {
        if (currentPrice == null || currentPrice == 0.0) return 0.0;
        return (getPriceDifference1D() / currentPrice) * 100;
    }

    public Boolean isHighConfidence() {
        return confidenceScore != null && confidenceScore > 0.8;
    }

    public Boolean isLowError() {
        return rmse != null && rmse < 500.0;
    }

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
}

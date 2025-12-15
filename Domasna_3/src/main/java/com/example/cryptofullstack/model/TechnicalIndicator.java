package com.example.cryptofullstack.model;

import jakarta.persistence.*;

@Entity
@Table(name = "TECHNICAL_INDICATOR")
public class TechnicalIndicator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;
    private String date;
    private String timeframe;

    // Осцилатори
    private Double rsi;
    private Double macd;
    private Double macdSignal;
    private Double stochasticK;
    private Double stochasticD;
    private Double adx;
    private Double cci;

    // Moving Averages
    private Double sma20;
    private Double ema12;
    private Double wma10;
    private Double bollingerUpper;
    private Double bollingerLower;
    private Double volumeSma20;

    // Сигнали
    private Boolean buySignal;
    private Boolean sellSignal;
    private Boolean holdSignal;
    private String signalDescription;

    // Constructors
    public TechnicalIndicator() {}

    public TechnicalIndicator(String symbol, String date, String timeframe) {
        this.symbol = symbol;
        this.date = date;
        this.timeframe = timeframe;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTimeframe() {
        return timeframe;
    }

    public void setTimeframe(String timeframe) {
        this.timeframe = timeframe;
    }

    public Double getRsi() {
        return rsi;
    }

    public void setRsi(Double rsi) {
        this.rsi = rsi;
    }

    public Double getMacd() {
        return macd;
    }

    public void setMacd(Double macd) {
        this.macd = macd;
    }

    public Double getMacdSignal() {
        return macdSignal;
    }

    public void setMacdSignal(Double macdSignal) {
        this.macdSignal = macdSignal;
    }

    public Double getStochasticK() {
        return stochasticK;
    }

    public void setStochasticK(Double stochasticK) {
        this.stochasticK = stochasticK;
    }

    public Double getStochasticD() {
        return stochasticD;
    }

    public void setStochasticD(Double stochasticD) {
        this.stochasticD = stochasticD;
    }

    public Double getAdx() {
        return adx;
    }

    public void setAdx(Double adx) {
        this.adx = adx;
    }

    public Double getCci() {
        return cci;
    }

    public void setCci(Double cci) {
        this.cci = cci;
    }

    public Double getSma20() {
        return sma20;
    }

    public void setSma20(Double sma20) {
        this.sma20 = sma20;
    }

    public Double getEma12() {
        return ema12;
    }

    public void setEma12(Double ema12) {
        this.ema12 = ema12;
    }

    public Double getWma10() {
        return wma10;
    }

    public void setWma10(Double wma10) {
        this.wma10 = wma10;
    }

    public Double getBollingerUpper() {
        return bollingerUpper;
    }

    public void setBollingerUpper(Double bollingerUpper) {
        this.bollingerUpper = bollingerUpper;
    }

    public Double getBollingerLower() {
        return bollingerLower;
    }

    public void setBollingerLower(Double bollingerLower) {
        this.bollingerLower = bollingerLower;
    }

    public Double getVolumeSma20() {
        return volumeSma20;
    }

    public void setVolumeSma20(Double volumeSma20) {
        this.volumeSma20 = volumeSma20;
    }

    public Boolean getBuySignal() {
        return buySignal;
    }

    public void setBuySignal(Boolean buySignal) {
        this.buySignal = buySignal;
    }

    public Boolean getSellSignal() {
        return sellSignal;
    }

    public void setSellSignal(Boolean sellSignal) {
        this.sellSignal = sellSignal;
    }

    public Boolean getHoldSignal() {
        return holdSignal;
    }

    public void setHoldSignal(Boolean holdSignal) {
        this.holdSignal = holdSignal;
    }

    public String getSignalDescription() {
        return signalDescription;
    }

    public void setSignalDescription(String signalDescription) {
        this.signalDescription = signalDescription;
    }
}
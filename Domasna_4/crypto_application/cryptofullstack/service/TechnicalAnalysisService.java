package com.example.cryptofullstack.service;

import com.example.cryptofullstack.model.CryptoRecord;
import com.example.cryptofullstack.model.TechnicalIndicator;
import com.example.cryptofullstack.repository.CryptoRecordRepository;
import com.example.cryptofullstack.repository.TechnicalIndicatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TechnicalAnalysisService {

    @Autowired
    private CryptoRecordRepository cryptoRecordRepository;

    @Autowired
    private TechnicalIndicatorRepository technicalIndicatorRepository;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int RSI_PERIOD = 14;
    private static final int MACD_FAST = 12;
    private static final int MACD_SLOW = 26;
    private static final int MACD_SIGNAL = 9;
    private static final int STOCHASTIC_PERIOD = 14;
    private static final int ADX_PERIOD = 14;
    private static final int CCI_PERIOD = 20;
    private static final int SMA_PERIOD = 20;
    private static final int EMA_PERIOD = 12;
    private static final int WMA_PERIOD = 10;
    private static final int BB_PERIOD = 20;
    private static final double BB_STD_DEV = 2.0;

    // ============== АНАЛИЗА ПО ВРЕМЕНСКА РАМКА ==============

    public Map<String, List<TechnicalIndicator>> analyzeSymbolAllTimeframes(String symbol) {
        Map<String, List<TechnicalIndicator>> results = new HashMap<>();
        results.put("1D", analyzeByTimeframe(symbol, 1));
        results.put("1W", analyzeByTimeframe(symbol, 7));
        results.put("1M", analyzeByTimeframe(symbol, 30));
        return results;
    }

    private List<TechnicalIndicator> analyzeByTimeframe(String symbol, int daysPerPeriod) {
        List<CryptoRecord> records = cryptoRecordRepository.findBySymbol(symbol)
                .stream()
                .sorted(Comparator.comparing(CryptoRecord::getDate))
                .toList();

        if (records.isEmpty()) {
            System.out.println("⚠️  Нема записи за симболот: " + symbol);
            return new ArrayList<>();
        }

        List<TechnicalIndicator> indicators = new ArrayList<>();
        String timeframeLabel = getTimeframeLabel(daysPerPeriod);

        Map<String, List<CryptoRecord>> groupedByPeriod = groupRecordsByPeriod(records, daysPerPeriod);

        System.out.println("📊 Анализа за " + symbol + " (" + timeframeLabel + "): " +
                groupedByPeriod.size() + " периоди");

        groupedByPeriod.forEach((periodKey, periodRecords) -> {
            if (periodRecords.size() >= 2) {
                try {
                    TechnicalIndicator indicator = new TechnicalIndicator();
                    indicator.setSymbol(symbol);
                    indicator.setDate(periodKey);
                    indicator.setTimeframe(timeframeLabel);

                    calculateAllIndicators(indicator, periodRecords);
                    generateSignals(indicator);

                    technicalIndicatorRepository.save(indicator);
                    indicators.add(indicator);

                } catch (Exception e) {
                    System.err.println(" Грешка при анализа на период " + periodKey + ": " + e.getMessage());
                }
            }
        });

        System.out.println("Генерирани " + indicators.size() + " индикатори за " + symbol + " (" + timeframeLabel + ")");
        return indicators;
    }

    private Map<String, List<CryptoRecord>> groupRecordsByPeriod(List<CryptoRecord> records, int daysPerPeriod) {
        Map<String, List<CryptoRecord>> grouped = new LinkedHashMap<>();

        for (CryptoRecord record : records) {
            try {
                // DateTime (yyyy-MM-dd HH:mm:ss), потоа земи го датумот
                LocalDateTime dateTime = LocalDateTime.parse(record.getDate().trim(), DATE_TIME_FORMATTER);
                LocalDate date = dateTime.toLocalDate();
                String key;

                if (daysPerPeriod == 1) {
                    key = date.format(DATE_FORMATTER);
                } else if (daysPerPeriod == 7) {
                    int year = date.getYear();
                    int week = date.get(WeekFields.ISO.weekOfWeekBasedYear());
                    key = String.format("%d-W%02d", year, week);
                } else if (daysPerPeriod == 30) {
                    int year = date.getYear();
                    int month = date.getMonthValue();
                    key = String.format("%d-M%02d", year, month);
                } else {
                    key = "UNKNOWN";
                }

                grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(record);

            } catch (Exception e) {
                System.err.println("Грешка при парсирање на датум: " + record.getDate());
            }
        }

        return grouped;
    }

    private String getTimeframeLabel(int days) {
        return switch (days) {
            case 1 -> "1D";
            case 7 -> "1W";
            case 30 -> "1M";
            default -> "UNKNOWN";
        };
    }

    // ============== ПРЕСМЕТКА НА ИНДИКАТОРИ ==============

    private void calculateAllIndicators(TechnicalIndicator indicator, List<CryptoRecord> records) {
        if (records == null || records.size() < 2) {
            System.err.println("⚠ Нема доволно записи за пресметка на индикатори");
            return;
        }

        List<CryptoRecord> sortedRecords = records.stream()
                .sorted(Comparator.comparing(CryptoRecord::getDate))
                .toList();

        List<Double> closes = sortedRecords.stream()
                .map(CryptoRecord::getClose)
                .filter(Objects::nonNull)
                .toList();

        List<Double> volumes = sortedRecords.stream()
                .map(CryptoRecord::getVolume)
                .filter(Objects::nonNull)
                .toList();

        List<Double> highs = sortedRecords.stream()
                .map(CryptoRecord::getHigh)
                .filter(Objects::nonNull)
                .toList();

        List<Double> lows = sortedRecords.stream()
                .map(CryptoRecord::getLow)
                .filter(Objects::nonNull)
                .toList();

        // Осцилатори (5)
        indicator.setRsi(calculateRSI(closes));

        double[] macdValues = calculateMACD(closes);
        indicator.setMacd(macdValues[0]);
        indicator.setMacdSignal(macdValues[1]);

        double[] stochasticValues = calculateStochastic(closes, highs, lows);
        indicator.setStochasticK(stochasticValues[0]);
        indicator.setStochasticD(stochasticValues[1]);

        indicator.setAdx(calculateADX(closes, highs, lows));
        indicator.setCci(calculateCCI(closes, highs, lows));

        // Moving Averages (5)
        indicator.setSma20(calculateSMA(closes, SMA_PERIOD));
        indicator.setEma12(calculateEMA(closes, EMA_PERIOD));
        indicator.setWma10(calculateWMA(closes, WMA_PERIOD));

        double[] bollingerValues = calculateBollingerBands(closes);
        indicator.setBollingerUpper(bollingerValues[0]);
        indicator.setBollingerLower(bollingerValues[1]);

        indicator.setVolumeSma20(calculateSMA(volumes, SMA_PERIOD));
    }

    // ============== ОСЦИЛАТОРИ ==============

    private Double calculateRSI(List<Double> closes) {
        if (closes.size() < RSI_PERIOD + 1) {
            return 50.0;
        }

        List<Double> gains = new ArrayList<>();
        List<Double> losses = new ArrayList<>();

        for (int i = 1; i < closes.size(); i++) {
            double change = closes.get(i) - closes.get(i - 1);
            gains.add(change > 0 ? change : 0.0);
            losses.add(change < 0 ? Math.abs(change) : 0.0);
        }

        double avgGain = gains.subList(0, RSI_PERIOD).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        double avgLoss = losses.subList(0, RSI_PERIOD).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0001);

        for (int i = RSI_PERIOD; i < gains.size(); i++) {
            avgGain = ((avgGain * (RSI_PERIOD - 1)) + gains.get(i)) / RSI_PERIOD;
            avgLoss = ((avgLoss * (RSI_PERIOD - 1)) + losses.get(i)) / RSI_PERIOD;
        }

        if (avgLoss == 0) return 100.0;

        double rs = avgGain / avgLoss;
        return 100.0 - (100.0 / (1.0 + rs));
    }

    private double[] calculateMACD(List<Double> closes) {
        if (closes.size() < MACD_SLOW + MACD_SIGNAL) {
            return new double[]{0.0, 0.0};
        }

        Double ema12 = calculateEMA(closes, MACD_FAST);
        Double ema26 = calculateEMA(closes, MACD_SLOW);

        if (ema12 == null || ema26 == null) {
            return new double[]{0.0, 0.0};
        }

        double macdLine = ema12 - ema26;

        List<Double> macdValues = new ArrayList<>();
        for (int i = MACD_SLOW; i < closes.size(); i++) {
            List<Double> subList = closes.subList(0, i + 1);
            Double fastEMA = calculateEMA(subList, MACD_FAST);
            Double slowEMA = calculateEMA(subList, MACD_SLOW);
            if (fastEMA != null && slowEMA != null) {
                macdValues.add(fastEMA - slowEMA);
            }
        }

        Double signalLine = calculateEMA(macdValues, MACD_SIGNAL);
        if (signalLine == null) {
            signalLine = macdLine;
        }

        return new double[]{macdLine, signalLine};
    }

    private double[] calculateStochastic(List<Double> closes, List<Double> highs, List<Double> lows) {
        int period = STOCHASTIC_PERIOD;

        if (closes.size() < period || highs.size() < period || lows.size() < period) {
            return new double[]{50.0, 50.0};
        }

        double currentClose = closes.get(closes.size() - 1);

        List<Double> recentHighs = highs.subList(highs.size() - period, highs.size());
        List<Double> recentLows = lows.subList(lows.size() - period, lows.size());

        double highestHigh = recentHighs.stream()
                .max(Double::compare)
                .orElse(currentClose);

        double lowestLow = recentLows.stream()
                .min(Double::compare)
                .orElse(currentClose);

        double k = 0.0;
        if (highestHigh != lowestLow) {
            k = ((currentClose - lowestLow) / (highestHigh - lowestLow)) * 100.0;
        }

        List<Double> kValues = new ArrayList<>();
        for (int i = period; i <= closes.size(); i++) {
            int start = Math.max(0, i - period);
            double closeK = closes.get(i - 1);

            List<Double> periodHighs = highs.subList(start, i);
            List<Double> periodLows = lows.subList(start, i);

            double periodHighest = periodHighs.stream().max(Double::compare).orElse(closeK);
            double periodLowest = periodLows.stream().min(Double::compare).orElse(closeK);

            if (periodHighest != periodLowest) {
                kValues.add(((closeK - periodLowest) / (periodHighest - periodLowest)) * 100.0);
            }
        }

        double d = kValues.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(k);

        return new double[]{k, d};
    }

    private Double calculateADX(List<Double> closes, List<Double> highs, List<Double> lows) {
        int period = ADX_PERIOD;

        if (closes.size() < period + 1 || highs.size() < period + 1 || lows.size() < period + 1) {
            return 25.0;
        }

        List<Double> trValues = new ArrayList<>();
        List<Double> plusDM = new ArrayList<>();
        List<Double> minusDM = new ArrayList<>();

        for (int i = 1; i < closes.size(); i++) {
            double highLow = Math.abs(highs.get(i) - lows.get(i));
            double highClose = Math.abs(highs.get(i) - closes.get(i - 1));
            double lowClose = Math.abs(lows.get(i) - closes.get(i - 1));
            double tr = Math.max(highLow, Math.max(highClose, lowClose));
            trValues.add(tr);

            double upMove = highs.get(i) - highs.get(i - 1);
            double downMove = lows.get(i - 1) - lows.get(i);

            if (upMove > downMove && upMove > 0) {
                plusDM.add(upMove);
                minusDM.add(0.0);
            } else if (downMove > upMove && downMove > 0) {
                plusDM.add(0.0);
                minusDM.add(downMove);
            } else {
                plusDM.add(0.0);
                minusDM.add(0.0);
            }
        }

        List<Double> plusDI = new ArrayList<>();
        List<Double> minusDI = new ArrayList<>();

        for (int i = period; i < trValues.size(); i++) {
            double sumTR = trValues.subList(i - period, i).stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            double sumPlusDM = plusDM.subList(i - period, i).stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            double sumMinusDM = minusDM.subList(i - period, i).stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            if (sumTR > 0) {
                plusDI.add(100.0 * sumPlusDM / sumTR);
                minusDI.add(100.0 * sumMinusDM / sumTR);
            } else {
                plusDI.add(0.0);
                minusDI.add(0.0);
            }
        }

        List<Double> dxValues = new ArrayList<>();
        for (int i = 0; i < plusDI.size(); i++) {
            double diSum = plusDI.get(i) + minusDI.get(i);
            if (diSum > 0) {
                double dx = 100.0 * Math.abs(plusDI.get(i) - minusDI.get(i)) / diSum;
                dxValues.add(dx);
            }
        }

        if (dxValues.isEmpty()) {
            return 25.0;
        }

        return calculateEMA(dxValues, period);
    }

    private Double calculateCCI(List<Double> closes, List<Double> highs, List<Double> lows) {
        int period = CCI_PERIOD;

        if (closes.size() < period || highs.size() < period || lows.size() < period) {
            return 0.0;
        }

        List<Double> typicalPrices = new ArrayList<>();
        for (int i = 0; i < closes.size(); i++) {
            double tp = (highs.get(i) + lows.get(i) + closes.get(i)) / 3.0;
            typicalPrices.add(tp);
        }

        List<Double> smaValues = new ArrayList<>();
        for (int i = period - 1; i < typicalPrices.size(); i++) {
            double sum = 0.0;
            for (int j = i - period + 1; j <= i; j++) {
                sum += typicalPrices.get(j);
            }
            smaValues.add(sum / period);
        }

        if (smaValues.isEmpty()) {
            return 0.0;
        }

        List<Double> meanDeviations = new ArrayList<>();
        for (int i = period - 1; i < typicalPrices.size(); i++) {
            double sma = smaValues.get(i - period + 1);
            double sumDev = 0.0;

            for (int j = i - period + 1; j <= i; j++) {
                sumDev += Math.abs(typicalPrices.get(j) - sma);
            }

            meanDeviations.add(sumDev / period);
        }

        if (meanDeviations.isEmpty() || meanDeviations.get(meanDeviations.size() - 1) == 0) {
            return 0.0;
        }

        double currentTP = typicalPrices.get(typicalPrices.size() - 1);
        double currentSMA = smaValues.get(smaValues.size() - 1);
        double currentMD = meanDeviations.get(meanDeviations.size() - 1);

        return (currentTP - currentSMA) / (0.015 * currentMD);
    }

    // ============== MOVING AVERAGES ==============

    private Double calculateSMA(List<Double> values, int period) {
        if (values == null || values.isEmpty() || values.size() < period) {
            return values != null && !values.isEmpty() ?
                    values.get(values.size() - 1) : 0.0;
        }

        return values.subList(values.size() - period, values.size())
                .stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    private Double calculateEMA(List<Double> values, int period) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }

        if (values.size() < period) {
            return calculateSMA(values, values.size());
        }

        double multiplier = 2.0 / (period + 1.0);

        List<Double> initialValues = values.subList(0, period);
        double sma = initialValues.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        double ema = sma;

        for (int i = period; i < values.size(); i++) {
            ema = (values.get(i) * multiplier) + (ema * (1 - multiplier));
        }

        return ema;
    }

    private Double calculateWMA(List<Double> values, int period) {
        if (values == null || values.isEmpty() || values.size() < period) {
            return values != null && !values.isEmpty() ?
                    values.get(values.size() - 1) : 0.0;
        }

        List<Double> recentValues = values.subList(values.size() - period, values.size());
        double weightedSum = 0.0;
        double weightSum = 0.0;

        for (int i = 0; i < recentValues.size(); i++) {
            double weight = period - i;
            weightedSum += recentValues.get(i) * weight;
            weightSum += weight;
        }

        return weightSum > 0 ? weightedSum / weightSum : 0.0;
    }

    private double[] calculateBollingerBands(List<Double> closes) {
        if (closes.size() < BB_PERIOD) {
            double lastClose = closes.isEmpty() ? 0.0 : closes.get(closes.size() - 1);
            return new double[]{lastClose, lastClose};
        }

        Double sma = calculateSMA(closes, BB_PERIOD);
        if (sma == null) {
            double lastClose = closes.get(closes.size() - 1);
            return new double[]{lastClose, lastClose};
        }

        List<Double> recentCloses = closes.subList(closes.size() - BB_PERIOD, closes.size());
        double variance = recentCloses.stream()
                .mapToDouble(c -> Math.pow(c - sma, 2))
                .average()
                .orElse(0.0);

        double stdDev = Math.sqrt(variance);

        double upperBand = sma + (BB_STD_DEV * stdDev);
        double lowerBand = sma - (BB_STD_DEV * stdDev);

        return new double[]{upperBand, lowerBand};
    }

    // ============== ГЕНЕРИРАЊЕ НА СИГНАЛИ ==============

    private void generateSignals(TechnicalIndicator indicator) {
        if (indicator.getRsi() == null || indicator.getMacd() == null) {
            indicator.setBuySignal(false);
            indicator.setSellSignal(false);
            indicator.setHoldSignal(true);
            indicator.setSignalDescription("HOLD - Недостапни податоци");
            return;
        }

        int bullishSignals = 0;
        int bearishSignals = 0;
        List<String> signalDetails = new ArrayList<>();

        if (indicator.getRsi() < 30) {
            bullishSignals++;
            signalDetails.add("RSI oversold");
        } else if (indicator.getRsi() > 70) {
            bearishSignals++;
            signalDetails.add("RSI overbought");
        }

        if (indicator.getMacd() != null && indicator.getMacdSignal() != null) {
            if (indicator.getMacd() > indicator.getMacdSignal()) {
                bullishSignals++;
                signalDetails.add("MACD bullish crossover");
            } else {
                bearishSignals++;
                signalDetails.add("MACD bearish crossover");
            }
        }

        if (indicator.getStochasticK() != null) {
            if (indicator.getStochasticK() < 20) {
                bullishSignals++;
                signalDetails.add("Stochastic oversold");
            } else if (indicator.getStochasticK() > 80) {
                bearishSignals++;
                signalDetails.add("Stochastic overbought");
            }
        }

        if (indicator.getCci() != null) {
            if (indicator.getCci() > 100) {
                bullishSignals++;
                signalDetails.add("CCI strong bullish");
            } else if (indicator.getCci() < -100) {
                bearishSignals++;
                signalDetails.add("CCI strong bearish");
            }
        }

        if (indicator.getSma20() != null &&
                indicator.getBollingerLower() != null &&
                indicator.getBollingerUpper() != null) {

            if (indicator.getSma20() < indicator.getBollingerLower()) {
                bullishSignals++;
                signalDetails.add("Price below lower Bollinger");
            } else if (indicator.getSma20() > indicator.getBollingerUpper()) {
                bearishSignals++;
                signalDetails.add("Price above upper Bollinger");
            }
        }

        String signalDescription = String.join(", ", signalDetails);

        if (bullishSignals > bearishSignals && bullishSignals >= 2) {
            indicator.setBuySignal(true);
            indicator.setSellSignal(false);
            indicator.setHoldSignal(false);
            indicator.setSignalDescription("BUY - " + signalDescription);
        } else if (bearishSignals > bullishSignals && bearishSignals >= 2) {
            indicator.setBuySignal(false);
            indicator.setSellSignal(true);
            indicator.setHoldSignal(false);
            indicator.setSignalDescription("SELL - " + signalDescription);
        } else {
            indicator.setBuySignal(false);
            indicator.setSellSignal(false);
            indicator.setHoldSignal(true);
            indicator.setSignalDescription("HOLD - " +
                    (signalDetails.isEmpty() ? "Неутрални сигнали" : signalDescription));
        }
    }

    // ============== ПОМОШНИ МЕТОДИ ==============

    public List<TechnicalIndicator> getLatestIndicators(String symbol, String timeframe) {
        return technicalIndicatorRepository.findBySymbolAndTimeframeOrderByDateDesc(symbol, timeframe);
    }

    public List<TechnicalIndicator> getIndicatorsBySymbol(String symbol) {
        return technicalIndicatorRepository.findBySymbol(symbol);
    }

    public void deleteAllIndicators() {
        technicalIndicatorRepository.deleteAll();
    }

    public Map<String, Object> toIndicatorResponse(TechnicalIndicator indicator) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("symbol", indicator.getSymbol());
        response.put("date", indicator.getDate());
        response.put("timeframe", indicator.getTimeframe());

        Map<String, Object> oscillators = new LinkedHashMap<>();
        oscillators.put("RSI", indicator.getRsi());
        oscillators.put("MACD", indicator.getMacd());
        oscillators.put("MACD_Signal", indicator.getMacdSignal());
        oscillators.put("Stochastic_K", indicator.getStochasticK());
        oscillators.put("Stochastic_D", indicator.getStochasticD());
        oscillators.put("ADX", indicator.getAdx());
        oscillators.put("CCI", indicator.getCci());
        response.put("oscillators", oscillators);

        Map<String, Object> movingAverages = new LinkedHashMap<>();
        movingAverages.put("SMA_20", indicator.getSma20());
        movingAverages.put("EMA_12", indicator.getEma12());
        movingAverages.put("WMA_10", indicator.getWma10());
        movingAverages.put("Bollinger_Upper", indicator.getBollingerUpper());
        movingAverages.put("Bollinger_Lower", indicator.getBollingerLower());
        movingAverages.put("Volume_SMA_20", indicator.getVolumeSma20());
        response.put("moving_averages", movingAverages);

        Map<String, Object> signals = new LinkedHashMap<>();
        signals.put("buy", indicator.getBuySignal());
        signals.put("sell", indicator.getSellSignal());
        signals.put("hold", indicator.getHoldSignal());
        signals.put("description", indicator.getSignalDescription());
        response.put("signals", signals);

        return response;
    }
}
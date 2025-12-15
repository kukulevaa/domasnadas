package com.example.cryptofullstack.controller;

import com.example.cryptofullstack.service.TechnicalAnalysisService;
import com.example.cryptofullstack.model.TechnicalIndicator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "*")
public class TechnicalAnalysisController {

    @Autowired
    private TechnicalAnalysisService technicalAnalysisService;

    /**
     * Анализирај даден симбол на сите временски рамки (1D, 1W, 1M)
     * GET /api/analysis/analyze/{symbol}
     */
    @GetMapping("/analyze/{symbol}")
    public ResponseEntity<?> analyzeSymbol(@PathVariable String symbol) {
        try {
            Map<String, List<TechnicalIndicator>> analysis = technicalAnalysisService.analyzeSymbolAllTimeframes(symbol);
            return ResponseEntity.ok(analysis);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи индикатори за даден симбол и временска рамка
     * GET /api/analysis/{symbol}/{timeframe}
     */
    @GetMapping("/{symbol}/{timeframe}")
    public ResponseEntity<?> getAnalysisByTimeframe(
            @PathVariable String symbol,
            @PathVariable String timeframe) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getLatestIndicators(symbol, timeframe);
            if (indicators.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "No data for " + symbol + " in " + timeframe));
            }
            return ResponseEntity.ok(indicators);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи последниот сигнал за даден симбол и временска рамка
     * GET /api/analysis/{symbol}/{timeframe}/latest
     */
    @GetMapping("/{symbol}/{timeframe}/latest")
    public ResponseEntity<?> getLatestSignal(
            @PathVariable String symbol,
            @PathVariable String timeframe) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getLatestIndicators(symbol, timeframe);
            if (indicators.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "No data available"));
            }

            TechnicalIndicator latest = indicators.get(0);
            Map<String, Object> response = technicalAnalysisService.toIndicatorResponse(latest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи BUY сигнали за даден симбол
     * GET /api/analysis/{symbol}/buy-signals
     */
    @GetMapping("/{symbol}/buy-signals")
    public ResponseEntity<?> getBuySignals(@PathVariable String symbol) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getIndicatorsBySymbol(symbol);
            List<Map<String, Object>> buySignals = new ArrayList<>();

            for (TechnicalIndicator indicator : indicators) {
                if (indicator.getBuySignal() != null && indicator.getBuySignal()) {
                    Map<String, Object> signal = new LinkedHashMap<>();
                    signal.put("symbol", indicator.getSymbol());
                    signal.put("date", indicator.getDate());
                    signal.put("timeframe", indicator.getTimeframe());
                    signal.put("description", indicator.getSignalDescription());
                    signal.put("rsi", indicator.getRsi());
                    buySignals.add(signal);
                }
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("symbol", symbol);
            response.put("buySignals", buySignals);
            response.put("count", buySignals.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи SELL сигнали за даден симбол
     * GET /api/analysis/{symbol}/sell-signals
     */
    @GetMapping("/{symbol}/sell-signals")
    public ResponseEntity<?> getSellSignals(@PathVariable String symbol) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getIndicatorsBySymbol(symbol);
            List<Map<String, Object>> sellSignals = new ArrayList<>();

            for (TechnicalIndicator indicator : indicators) {
                if (indicator.getSellSignal() != null && indicator.getSellSignal()) {
                    Map<String, Object> signal = new LinkedHashMap<>();
                    signal.put("symbol", indicator.getSymbol());
                    signal.put("date", indicator.getDate());
                    signal.put("timeframe", indicator.getTimeframe());
                    signal.put("description", indicator.getSignalDescription());
                    signal.put("rsi", indicator.getRsi());
                    sellSignals.add(signal);
                }
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("symbol", symbol);
            response.put("sellSignals", sellSignals);
            response.put("count", sellSignals.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи статистика за даден симбол
     * GET /api/analysis/{symbol}/statistics
     */
    @GetMapping("/{symbol}/statistics")
    public ResponseEntity<?> getStatistics(@PathVariable String symbol) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getIndicatorsBySymbol(symbol);

            if (indicators.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "No data for symbol: " + symbol));
            }

            // Пресметај просеци
            double avgRsi = indicators.stream()
                    .map(TechnicalIndicator::getRsi)
                    .filter(Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);

            double avgSma = indicators.stream()
                    .map(TechnicalIndicator::getSma20)
                    .filter(Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);

            long buyCount = indicators.stream()
                    .filter(i -> i.getBuySignal() != null && i.getBuySignal())
                    .count();

            long sellCount = indicators.stream()
                    .filter(i -> i.getSellSignal() != null && i.getSellSignal())
                    .count();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("symbol", symbol);
            response.put("totalRecords", indicators.size());
            response.put("avgRsi", String.format("%.2f", avgRsi));
            response.put("avgSma20", String.format("%.2f", avgSma));
            response.put("buySignalsCount", buyCount);
            response.put("sellSignalsCount", sellCount);
            response.put("timestamp", new Date());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Земи сите индикатори за даден симбол
     * GET /api/analysis/symbol/{symbol}
     */
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<?> getIndicatorsBySymbol(@PathVariable String symbol) {
        try {
            List<TechnicalIndicator> indicators = technicalAnalysisService.getIndicatorsBySymbol(symbol);

            if (indicators.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "No data for symbol: " + symbol));
            }

            List<Map<String, Object>> responses = new ArrayList<>();
            for (TechnicalIndicator indicator : indicators) {
                responses.add(technicalAnalysisService.toIndicatorResponse(indicator));
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("symbol", symbol);
            response.put("totalRecords", responses.size());
            response.put("indicators", responses);
            response.put("timestamp", new Date());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
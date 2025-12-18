#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
LSTM Model za Predvidiuvanje na Ceni na Kripto Valuti
FINAL FIXED VERSION - SO FEEDBACK!

KORISTI: python lstm_model_advanced_FULL.py SYMBOL CSV_FILE
Primer: python lstm_model_advanced_FULL.py BTC end_results.csv
"""

import os
import sys
import json
import warnings
import numpy as np
import pandas as pd
from datetime import datetime

sys.stdout.reconfigure(encoding='utf-8')
os.environ['TF_CPP_MIN_LOG_LEVEL'] = '2'
warnings.filterwarnings('ignore')

try:
    from sklearn.preprocessing import MinMaxScaler
    from sklearn.metrics import mean_squared_error, mean_absolute_percentage_error, r2_score
    import tensorflow as tf
    from tensorflow.keras.models import Sequential
    from tensorflow.keras.layers import LSTM, Dense, Dropout
    from tensorflow.keras.optimizers import Adam
except ImportError:
    print("[ERROR] Biblioteki ne se najdeni!")
    sys.exit(1)

JSON_OUTPUT = "C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\lstm_predictions.json"
LOOKBACK = 30
TEST_SPLIT = 0.3
EPOCHS = 50
BATCH_SIZE = 32

class LSTMPredictor:
    def __init__(self, symbol):
        self.symbol = symbol.upper()
        self.scaler = MinMaxScaler(feature_range=(0, 1))
        self.model = None
        self.rmse = 0.0
        self.mape = 0.0
        self.r2 = 0.0
        self.last_price = 0.0

    def load_data(self, df):
        print(f"[INFO] Chitam podatoci za {self.symbol}...")

        # Proverka za symbol kolona
        if 'Symbol' in df.columns:
            symbol_col = 'Symbol'
        elif 'symbol' in df.columns:
            symbol_col = 'symbol'
        else:
            print("[ERROR] Nema Symbol kolona!")
            return None

        data = df[df[symbol_col] == self.symbol].copy()

        if len(data) < 50:
            print(f"[ERROR] Premalo podatoci za {self.symbol} ({len(data)} redovi)")
            return None

        print(f"[OK] Pronajden {self.symbol} so {len(data)} redovi")

        # Proverka za date kolona
        if 'Date' in data.columns:
            data = data.sort_values('Date').reset_index(drop=True)
        elif 'date' in data.columns:
            data = data.sort_values('date').reset_index(drop=True)

        # Proverka za close kolona
        if 'Close' in data.columns:
            prices = data['Close'].values.reshape(-1, 1)
        elif 'close' in data.columns:
            prices = data['close'].values.reshape(-1, 1)
        else:
            print("[ERROR] Nema Close kolona!")
            return None

        return prices

    def prepare(self, prices):
        print(f"[INFO] Priprema na podatoci...")
        scaled = self.scaler.fit_transform(prices)

        X, y = [], []
        for i in range(len(scaled) - LOOKBACK):
            X.append(scaled[i:i+LOOKBACK])
            y.append(scaled[i+LOOKBACK])

        X = np.array(X)
        y = np.array(y)

        split = int(len(X) * (1 - TEST_SPLIT))
        X_train, X_test = X[:split], X[split:]
        y_train, y_test = y[:split], y[split:]

        self.last_price = float(prices[-1][0])

        print(f"[OK] Train: {len(X_train)}, Test: {len(X_test)}")

        return X_train, X_test, y_train, y_test

    def train(self, X_train, X_test, y_train, y_test):
        print(f"[INFO] LSTM model...")
        self.model = Sequential([
            LSTM(50, return_sequences=True, input_shape=(LOOKBACK, 1)),
            Dropout(0.2),
            LSTM(50),
            Dropout(0.2),
            Dense(25),
            Dense(1)
        ])

        print(f"[INFO] Kompajliranje...")
        self.model.compile(optimizer=Adam(learning_rate=0.001), loss='mse')

        print(f"[INFO] Treniranje ({EPOCHS} epohi)...")
        self.model.fit(X_train, y_train, epochs=EPOCHS, batch_size=BATCH_SIZE,
                       validation_split=0.1, verbose=0)

        print(f"[INFO] Evaluacija...")
        pred = self.model.predict(X_test, verbose=0)
        self.rmse = float(np.sqrt(mean_squared_error(y_test, pred)))
        self.mape = float(mean_absolute_percentage_error(y_test, pred))
        self.r2 = float(r2_score(y_test, pred))

        print(f"[OK] RMSE: {self.rmse:.4f}, MAPE: {self.mape:.4f}, R2: {self.r2:.4f}")

    def predict(self, X_train):
        print(f"[INFO] Predvidiuvanje za 7 denovi...")
        seq = X_train[-1].copy()
        preds = []

        for _ in range(7):
            p = self.model.predict(np.array([seq]), verbose=0)[0][0]
            preds.append(p)
            seq = np.append(seq[1:], p).reshape(-1, 1)

        preds = self.scaler.inverse_transform(np.array(preds).reshape(-1, 1))
        return preds.flatten().tolist()

    def save_json(self, predictions):
        print(f"[INFO] Zapishi vo JSON...")
        if os.path.exists(JSON_OUTPUT):
            with open(JSON_OUTPUT, 'r', encoding='utf-8') as f:
                data = json.load(f)
        else:
            data = {}

        pred_1d = predictions[0] if predictions else self.last_price
        trend = "UP" if pred_1d > self.last_price else ("DOWN" if pred_1d < self.last_price else "STABLE")

        result = {
            "symbol": self.symbol,
            "timestamp": datetime.now().isoformat(),
            "last_price": round(self.last_price, 8),
            "predicted_price_1d": round(pred_1d, 8),
            "predictions": [round(p, 8) for p in predictions],
            "rmse": round(self.rmse, 8),
            "mape": round(self.mape, 6),
            "r2": round(self.r2, 6),
            "trend": trend
        }

        if self.symbol not in data:
            data[self.symbol] = []
        data[self.symbol].insert(0, result)

        with open(JSON_OUTPUT, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=2, ensure_ascii=False)

        print(f"[OK] JSON zapishano!")

def main():
    if len(sys.argv) < 3:
        print("[ERROR] Koristi: python lstm_model_advanced_FULL.py SYMBOL CSV_FILE")
        sys.exit(1)

    symbol = sys.argv[1]
    csv_file = sys.argv[2]

    print(f"\n{'='*60}")
    print(f"LSTM MODEL ZA {symbol}")
    print(f"{'='*60}\n")

    try:
        df = pd.read_csv(csv_file)

        p = LSTMPredictor(symbol)
        prices = p.load_data(df)
        if prices is None:
            sys.exit(1)

        X_train, X_test, y_train, y_test = p.prepare(prices)
        p.train(X_train, X_test, y_train, y_test)

        preds = p.predict(X_train)
        p.save_json(preds)

        print(f"\n{'='*60}")
        print(f"[OK] {symbol} - USPESHNO!")
        print(f"{'='*60}\n")

        sys.exit(0)
    except Exception as e:
        print(f"\n[ERROR] {str(e)}\n")
        sys.exit(1)

if __name__ == "__main__":
    main()
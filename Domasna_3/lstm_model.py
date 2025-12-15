

import pandas as pd
import numpy as np
import tensorflow as tf
from tensorflow import keras
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import LSTM, Dense, Dropout
from tensorflow.keras.optimizers import Adam
from sklearn.preprocessing import MinMaxScaler
from sklearn.metrics import mean_squared_error, mean_absolute_percentage_error, r2_score
import json
import warnings
from datetime import datetime, timedelta
from pathlib import Path

warnings.filterwarnings('ignore')

class LSTMPricePredictor:
    def __init__(self, csv_path="end_results.csv", lookback_period=30, prediction_days=7):
        """
        Инијализација на LSTM предикатор
        
        Args:
            csv_path: Патека до CSV со историски податоци
            lookback_period: Број на денови за учење (default: 30)
            prediction_days: Број на денови за предвидување (default: 7)
        """
        self.csv_path = csv_path
        self.lookback_period = lookback_period
        self.prediction_days = prediction_days
        self.scalers = {}  # Скалери по симбол
        self.models = {}   # Модели по симбол
        self.predictions = {}  # Предвидување по симбол
        
    def load_data(self):
        """Вчитување на податоци од CSV"""
        print("📂 Вчитување на податоци од CSV...")
        try:
            self.df = pd.read_csv(self.csv_path)
            self.df['date'] = pd.to_datetime(self.df['date'])
            self.df = self.df.sort_values(by=['symbol', 'date'])
            print(f"Вчитани {len(self.df)} записи")
            print(f"Симболи: {self.df['symbol'].nunique()}")
            return self.df
        except FileNotFoundError:
            print(f"CSV датотека не пронајдена: {self.csv_path}")
            return None
    
    def prepare_data_for_symbol(self, symbol):
        """Подготовка на податоци за конкретен симбол"""
        print(f"\nПодготовка на податоци за {symbol}...")
        
        # Филтрирање по симбол
        symbol_data = self.df[self.df['symbol'] == symbol].copy()
        symbol_data = symbol_data.sort_values('date')
        
        if len(symbol_data) < self.lookback_period + 5:
            print(f" Недостатно податоци за {symbol} (потребни минимум {self.lookback_period + 5})")
            return None
        
        # Користење на 'close' цена
        data = symbol_data[['close']].values.astype(float)
        
        # Скалирање (0-1)
        scaler = MinMaxScaler(feature_range=(0, 1))
        scaled_data = scaler.fit_transform(data)
        self.scalers[symbol] = scaler
        
        # Креирање на training и test сетови (70% training, 30% test)
        train_size = int(len(scaled_data) * 0.7)
        train_data = scaled_data[:train_size]
        test_data = scaled_data[train_size:]
        
        # Креирање на X и Y за LSTM
        X_train, y_train = self._create_sequences(train_data, self.lookback_period)
        X_test, y_test = self._create_sequences(test_data, self.lookback_period)
        
        # Reshape за LSTM (samples, timesteps, features)
        X_train = X_train.reshape((X_train.shape[0], X_train.shape[1], 1))
        X_test = X_test.reshape((X_test.shape[0], X_test.shape[1], 1))
        
        print(f"Training сет: {X_train.shape[0]} примери")
        print(f"Test сет: {X_test.shape[0]} примери")
        
        return {
            'X_train': X_train,
            'y_train': y_train,
            'X_test': X_test,
            'y_test': y_test,
            'test_data': test_data,
            'scaler': scaler,
            'symbol_data': symbol_data
        }
    
    def _create_sequences(self, data, seq_length):
        """Креирање на временски серии за LSTM"""
        X, y = [], []
        for i in range(len(data) - seq_length):
            X.append(data[i:i+seq_length])
            y.append(data[i+seq_length])
        return np.array(X), np.array(y)
    
    def build_model(self, symbol):
        """Градба на LSTM модел"""
        print(f"Градба на LSTM модел за {symbol}...")
        
        model = Sequential([
            LSTM(50, activation='relu', input_shape=(self.lookback_period, 1)),
            Dropout(0.2),
            LSTM(50, activation='relu'),
            Dropout(0.2),
            Dense(25, activation='relu'),
            Dense(1)
        ])
        
        model.compile(optimizer=Adam(learning_rate=0.001), loss='mse', metrics=['mae'])
        print(f"Модел создан")
        return model
    
    def train_model(self, symbol, X_train, y_train, X_test, y_test, epochs=50):
        """Обучување на моделот"""
        print(f"Обучување на моделот за {symbol}...")
        
        model = self.build_model(symbol)
        

        history = model.fit(
            X_train, y_train,
            epochs=epochs,
            batch_size=16,
            validation_data=(X_test, y_test),
            verbose=0
        )
        
        self.models[symbol] = model
        print(f"Обучување завршено")
        return history
    
    def evaluate_model(self, symbol, X_test, y_test, test_data, scaler):

        print(f"Евалуација на моделот за {symbol}...")
        
        model = self.models[symbol]
        
        # Предвидување на test сетот
        y_pred = model.predict(X_test, verbose=0)
        
        # Инверзна трансформација
        y_test_real = scaler.inverse_transform(y_test)
        y_pred_real = scaler.inverse_transform(y_pred)
        
        # Метрики
        rmse = np.sqrt(mean_squared_error(y_test_real, y_pred_real))
        mape = mean_absolute_percentage_error(y_test_real, y_pred_real)
        r2 = r2_score(y_test_real, y_pred_real)
        
        print(f"✅ RMSE: ${rmse:.2f}")
        print(f"✅ MAPE: {mape:.2f}%")
        print(f"✅ R²: {r2:.4f}")
        
        return {
            'rmse': float(rmse),
            'mape': float(mape),
            'r2': float(r2)
        }
    
    def predict_future(self, symbol, symbol_data, scaler, num_predictions=7):
        """Предвидување на идни цени"""
        print(f"🔮 Предвидување за {symbol}...")
        
        model = self.models[symbol]
        
        # Користење на последните lookback_period денови
        data = symbol_data[['close']].values.astype(float)
        scaled_data = scaler.transform(data)
        
        # Последните lookback_period денови
        last_sequence = scaled_data[-self.lookback_period:].reshape((1, self.lookback_period, 1))
        
        predictions = []
        current_sequence = last_sequence.copy()
        
        # Предвидување за следните num_predictions денови
        for _ in range(num_predictions):
            next_pred = model.predict(current_sequence, verbose=0)[0][0]
            predictions.append(next_pred)
            
            # Ажурирање на секвенцата за следната итерација
            new_sequence = np.append(current_sequence[0][1:], [[next_pred]], axis=0)
            current_sequence = new_sequence.reshape((1, self.lookback_period, 1))
        
        # Инверзна трансформација
        predictions = np.array(predictions).reshape(-1, 1)
        predictions_real = scaler.inverse_transform(predictions)
        
        # Генерирање на датуми
        last_date = symbol_data['date'].max()
        future_dates = [last_date + timedelta(days=i+1) for i in range(num_predictions)]
        
        predictions_data = []
        last_price = float(symbol_data[['close']].iloc[-1].values[0])
        
        for i, (date, pred) in enumerate(zip(future_dates, predictions_real)):
            change = ((float(pred[0]) - last_price) / last_price) * 100 if i == 0 else 0
            predictions_data.append({
                'date': date.strftime('%Y-%m-%d'),
                'predicted_price': float(pred[0]),
                'day': i + 1,
                'change_percent': float(change)
            })

        self.predictions[symbol] = predictions_data
        print(f"Predicted prices for {symbol}: ${predictions_data[-1]['predicted_price']:.2f}")





        return predictions_data
    
    def run_full_pipeline(self, symbols=None):
        """Целосен pipeline за LSTM предвидување"""
        print("\n" + "="*80)
        print("LSTM ПРЕДВИДУВАЊЕ НА ЦЕНИ - ЦЕЛОСЕН PIPELINE")
        print("="*80)
        
        # Вчитување на податоци
        self.load_data()
        
        if symbols is None:
            symbols = self.df['symbol'].unique()[:10]  # Топ 10 симболи
        
        results = {}
        
        for symbol in symbols:
            print(f"\n{'─'*80}")
            print(f"ОБРАБОТКА НА: {symbol}")
            print(f"{'─'*80}")
            
            try:
                # Подготовка на податоци
                data = self.prepare_data_for_symbol(symbol)
                if data is None:
                    continue
                
                # Обучување на модел
                self.train_model(
                    symbol,
                    data['X_train'],
                    data['y_train'],
                    data['X_test'],
                    data['y_test'],
                    epochs=50
                )
                
                # Евалуација
                metrics = self.evaluate_model(
                    symbol,
                    data['X_test'],
                    data['y_test'],
                    data['test_data'],
                    data['scaler']
                )
                
                # Предвидување на идни цени
                predictions = self.predict_future(
                    symbol,
                    data['symbol_data'],
                    data['scaler'],
                    self.prediction_days
                )
                
                results[symbol] = {
                    'metrics': metrics,
                    'predictions': predictions,
                    'last_price': float(data['symbol_data']['close'].iloc[-1]),
                    'average_predicted_price': float(np.mean([p['predicted_price'] for p in predictions]))
                }
                
            except Exception as e:
                print(f"Грешка при обработка на {symbol}: {str(e)}")
                continue
        
        print("\n" + "="*80)
        print("PIPELINE ЗАВРШЕН")
        print("="*80)
        
        return results
    
    def save_results(self, results, output_file="lstm_predictions.json"):
        """Сохранување на резултатите во JSON"""
        print(f"\nСохранување на резултатите во {output_file}...")
        
        output_data = {
            'timestamp': datetime.now().isoformat(),
            'lookback_period': self.lookback_period,
            'prediction_days': self.prediction_days,
            'predictions': results
        }
        
        with open(output_file, 'w') as f:
            json.dump(output_data, f, indent=4)
        
        print(f"Резултатите сохранени")
        return output_file



if __name__ == "__main__":
    # Инијализација
    predictor = LSTMPricePredictor(
        csv_path="end_results.csv",
        lookback_period=30,
        prediction_days=7
    )
    
    # Полнување на pipeline
    results = predictor.run_full_pipeline(symbols=None)
    
    # Сохранување на резултатите
    predictor.save_results(results, "lstm_predictions.json")
    
    print("\nLSTM предвидување комплетирано!")
    print("JSON резултатите можат да се вчитаат во Spring Boot апликацијата")

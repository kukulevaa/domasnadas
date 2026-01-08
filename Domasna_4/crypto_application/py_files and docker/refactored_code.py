# file: lstm_model_refactored.py
#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
LSTM Model за Предвидување на Цени на Крипто Валути - REFACTORED VERSION
Имплементација на Strategy Pattern за модуларност и флексибилност

Користи: python lstm_model_refactored.py SYMBOL CSV_FILE [MODEL_TYPE]
Пример: python lstm_model_refactored.py BTC end_results.csv LSTM
         python lstm_model_refactored.py BTC end_results.csv GRU
"""

import os
import sys
import json
import warnings
import numpy as np
import pandas as pd
from datetime import datetime
from abc import ABC, abstractmethod
from dataclasses import dataclass
from typing import Optional, Tuple, List, Dict, Any
from enum import Enum

sys.stdout.reconfigure(encoding='utf-8')
os.environ['TF_CPP_MIN_LOG_LEVEL'] = '2'
warnings.filterwarnings('ignore')

try:
    from sklearn.preprocessing import MinMaxScaler
    from sklearn.metrics import mean_squared_error, mean_absolute_percentage_error, r2_score
    import tensorflow as tf
    from tensorflow.keras.models import Sequential
    from tensorflow.keras.layers import LSTM, Dense, Dropout, GRU, Bidirectional
    from tensorflow.keras.optimizers import Adam, RMSprop
except ImportError as e:
    print(f"[ГРЕШКА] Библиотеки не се најдени: {e}")
    sys.exit(1)

# ========== КОНФИГУРАЦИЈА ==========
@dataclass
class ModelConfig:
    """Конфигурациска класа за модел параметри"""
    lookback_period: int = 30
    test_split: float = 0.3
    epochs: int = 50
    batch_size: int = 32
    learning_rate: float = 0.001
    dropout_rate: float = 0.2
    lstm_units: int = 50
    dense_units: int = 25
    
    @classmethod
    def create_advanced_config(cls) -> 'ModelConfig':
        """Креирај напредна конфигурација"""
        return cls(
            lookback_period=60,
            epochs=100,
            batch_size=64,
            learning_rate=0.0005,
            dropout_rate=0.3,
            lstm_units=100,
            dense_units=50
        )

# ========== STRATEGY ИНТЕРФЕЈСИ ==========

class DataLoaderStrategy(ABC):
    """Стратегија за вчитување и подготовка на податоци"""
    
    @abstractmethod
    def load_data(self, df: pd.DataFrame, symbol: str) -> Optional[np.ndarray]:
        """Вчитај податоци за даден симбол"""
        pass
    
    @abstractmethod
    def prepare_sequences(self, data: np.ndarray, lookback: int) -> Tuple[np.ndarray, np.ndarray]:
        """Подготви секвенци за тренирање"""
        pass

class ModelBuilderStrategy(ABC):
    """Стратегија за градење на невронска мрежа"""
    
    @abstractmethod
    def build_model(self, input_shape: Tuple[int, int], config: ModelConfig) -> tf.keras.Model:
        """Изгради модел со дадена архитектура"""
        pass
    
    @abstractmethod
    def get_optimizer(self, config: ModelConfig) -> tf.keras.optimizers.Optimizer:
        """Врати оптимизатор за моделот"""
        pass

class TrainerStrategy(ABC):
    """Стратегија за тренирање на моделот"""
    
    @abstractmethod
    def train_model(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        y_train: np.ndarray,
        X_test: np.ndarray,
        y_test: np.ndarray,
        config: ModelConfig
    ) -> Tuple[tf.keras.Model, Dict[str, float]]:
        """Тренирај модел и врати метрики"""
        pass

class PredictorStrategy(ABC):
    """Стратегија за предвидување"""
    
    @abstractmethod
    def predict_future(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        steps: int
    ) -> np.ndarray:
        """Направи предвидување за идните периоди"""
        pass

# ========== КОНКРЕТНИ СТРАТЕГИИ ==========

class CryptocurrencyDataLoader(DataLoaderStrategy):
    """Конкретна стратегија за вчитување на крипто податоци"""
    
    def load_data(self, df: pd.DataFrame, symbol: str) -> Optional[np.ndarray]:
        """Вчитај крипто податоци за даден симбол"""
        print(f"[ИНФО] Вчитувам податоци за {symbol}...")
        
        # Провери за симбол колона
        symbol_col = self._find_column(df, ['Symbol', 'symbol'])
        if not symbol_col:
            print("[ГРЕШКА] Нема Symbol колона!")
            return None
        
        # Филтрирај по симбол
        symbol_data = df[df[symbol_col] == symbol].copy()
        
        if len(symbol_data) < 50:
            print(f"[ГРЕШКА] Премногу малку податоци за {symbol} ({len(symbol_data)} редови)")
            return None
        
        print(f"[OK] Најден {symbol} со {len(symbol_data)} редови")
        
        # Сортирај по датум
        date_col = self._find_column(symbol_data, ['Date', 'date'])
        if date_col:
            symbol_data = symbol_data.sort_values(date_col).reset_index(drop=True)
        
        # Земи цени
        price_col = self._find_column(symbol_data, ['Close', 'close'])
        if not price_col:
            print("[ГРЕШКА] Нема Close колона!")
            return None
        
        prices = symbol_data[price_col].values.reshape(-1, 1)
        return prices
    
    def prepare_sequences(self, data: np.ndarray, lookback: int) -> Tuple[np.ndarray, np.ndarray]:
        """Подготви временски секвенци"""
        scaled_data = data  # Во реалност би се скалирале
        X, y = [], []
        
        for i in range(len(scaled_data) - lookback):
            X.append(scaled_data[i:i + lookback])
            y.append(scaled_data[i + lookback])
        
        return np.array(X), np.array(y)
    
    def _find_column(self, df: pd.DataFrame, possible_names: List[str]) -> Optional[str]:
        """Најди колона од листа на можни имиња"""
        for name in possible_names:
            if name in df.columns:
                return name
        return None

class LSTMModelBuilder(ModelBuilderStrategy):
    """Конкретна стратегија за градење LSTM модел"""
    
    def build_model(self, input_shape: Tuple[int, int], config: ModelConfig) -> tf.keras.Model:
        """Изгради LSTM модел"""
        model = Sequential([
            LSTM(config.lstm_units, return_sequences=True, input_shape=input_shape),
            Dropout(config.dropout_rate),
            LSTM(config.lstm_units),
            Dropout(config.dropout_rate),
            Dense(config.dense_units, activation='relu'),
            Dense(1)
        ])
        return model
    
    def get_optimizer(self, config: ModelConfig) -> tf.keras.optimizers.Optimizer:
        """Adam оптимизатор со learning rate"""
        return Adam(learning_rate=config.learning_rate)

class GRUModelBuilder(ModelBuilderStrategy):
    """Конкретна стратегија за градење GRU модел"""
    
    def build_model(self, input_shape: Tuple[int, int], config: ModelConfig) -> tf.keras.Model:
        """Изгради GRU модел"""
        model = Sequential([
            GRU(config.lstm_units, return_sequences=True, input_shape=input_shape),
            Dropout(config.dropout_rate),
            GRU(config.lstm_units),
            Dropout(config.dropout_rate),
            Dense(config.dense_units, activation='relu'),
            Dense(1)
        ])
        return model
    
    def get_optimizer(self, config: ModelConfig) -> tf.keras.optimizers.Optimizer:
        """RMSprop оптимизатор"""
        return RMSprop(learning_rate=config.learning_rate)

class BidirectionalLSTMModelBuilder(ModelBuilderStrategy):
    """Конкретна стратегија за градење Bidirectional LSTM модел"""
    
    def build_model(self, input_shape: Tuple[int, int], config: ModelConfig) -> tf.keras.Model:
        """Изгради Bidirectional LSTM модел"""
        model = Sequential([
            Bidirectional(LSTM(config.lstm_units, return_sequences=True), input_shape=input_shape),
            Dropout(config.dropout_rate),
            Bidirectional(LSTM(config.lstm_units)),
            Dropout(config.dropout_rate),
            Dense(config.dense_units, activation='relu'),
            Dense(1)
        ])
        return model
    
    def get_optimizer(self, config: ModelConfig) -> tf.keras.optimizers.Optimizer:
        """Adam оптимизатор со поголем learning rate"""
        return Adam(learning_rate=config.learning_rate * 2)

class StandardTrainer(TrainerStrategy):
    """Конкретна стратегија за тренирање на модел"""
    
    def train_model(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        y_train: np.ndarray,
        X_test: np.ndarray,
        y_test: np.ndarray,
        config: ModelConfig
    ) -> Tuple[tf.keras.Model, Dict[str, float]]:
        """Тренирај модел со стандарден пристап"""
        print(f"[ИНФО] Компајлирам модел...")
        optimizer = Adam(learning_rate=config.learning_rate)
        model.compile(optimizer=optimizer, loss='mse')
        
        print(f"[ИНФО] Тренирам модел ({config.epochs} епохи)...")
        history = model.fit(
            X_train, y_train,
            epochs=config.epochs,
            batch_size=config.batch_size,
            validation_split=0.1,
            verbose=0
        )
        
        print(f"[ИНФО] Евалуација на моделот...")
        predictions = model.predict(X_test, verbose=0)
        
        metrics = {
            'rmse': float(np.sqrt(mean_squared_error(y_test, predictions))),
            'mape': float(mean_absolute_percentage_error(y_test, predictions)),
            'r2': float(r2_score(y_test, predictions))
        }
        
        print(f"[OK] RMSE: {metrics['rmse']:.4f}, MAPE: {metrics['mape']:.4f}, R2: {metrics['r2']:.4f}")
        
        return model, metrics

class AdvancedTrainer(TrainerStrategy):
    """Конкретна стратегија за напредно тренирање"""
    
    def train_model(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        y_train: np.ndarray,
        X_test: np.ndarray,
        y_test: np.ndarray,
        config: ModelConfig
    ) -> Tuple[tf.keras.Model, Dict[str, float]]:
        """Тренирај модел со early stopping и checkpointing"""
        print(f"[ИНФО] Компајлирам модел...")
        optimizer = Adam(learning_rate=config.learning_rate)
        model.compile(optimizer=optimizer, loss='mse', metrics=['mae'])
        
        # Callbacks за подобро тренирање
        callbacks = [
            tf.keras.callbacks.EarlyStopping(
                monitor='val_loss',
                patience=10,
                restore_best_weights=True
            ),
            tf.keras.callbacks.ReduceLROnPlateau(
                monitor='val_loss',
                factor=0.5,
                patience=5,
                min_lr=1e-6
            )
        ]
        
        print(f"[ИНФО] Тренирам модел со early stopping...")
        history = model.fit(
            X_train, y_train,
            epochs=config.epochs,
            batch_size=config.batch_size,
            validation_split=0.2,
            callbacks=callbacks,
            verbose=0
        )
        
        # Најдете најдобра епоха
        best_epoch = np.argmin(history.history['val_loss'])
        print(f"[ИНФО] Најдобра епоха: {best_epoch + 1}")
        
        predictions = model.predict(X_test, verbose=0)
        
        metrics = {
            'rmse': float(np.sqrt(mean_squared_error(y_test, predictions))),
            'mape': float(mean_absolute_percentage_error(y_test, predictions)),
            'r2': float(r2_score(y_test, predictions)),
            'best_epoch': int(best_epoch + 1),
            'final_loss': float(history.history['loss'][-1]),
            'val_loss': float(history.history['val_loss'][-1])
        }
        
        print(f"[OK] RMSE: {metrics['rmse']:.4f}, MAPE: {metrics['mape']:.4f}, R2: {metrics['r2']:.4f}")
        
        return model, metrics

class StandardPredictor(PredictorStrategy):
    """Конкретна стратегија за предвидување"""
    
    def predict_future(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        steps: int
    ) -> np.ndarray:
        """Предвиди идни вредности користејќи рекурентно предвидување"""
        print(f"[ИНФО] Предвидувам за {steps} дена...")
        sequence = X_train[-1].copy()
        predictions = []
        
        for _ in range(steps):
            # Предвиди следна вредност
            next_pred = model.predict(np.array([sequence]), verbose=0)[0][0]
            predictions.append(next_pred)
            
            # Ажурирај ја секвенцата
            sequence = np.append(sequence[1:], next_pred).reshape(-1, 1)
        
        return np.array(predictions)

class MonteCarloPredictor(PredictorStrategy):
    """Конкретна стратегија за Monte Carlo предвидување"""
    
    def __init__(self, n_simulations: int = 100):
        self.n_simulations = n_simulations
    
    def predict_future(
        self, 
        model: tf.keras.Model, 
        X_train: np.ndarray, 
        steps: int
    ) -> np.ndarray:
        """Предвиди користејќи Monte Carlo симулација"""
        print(f"[ИНФО] Monte Carlo предвидување ({self.n_simulations} симулации)...")
        all_predictions = []
        
        for sim in range(self.n_simulations):
            sequence = X_train[-1].copy()
            sim_predictions = []
            
            for _ in range(steps):
                # Додади мал шум за различност
                noisy_sequence = sequence + np.random.normal(0, 0.01, sequence.shape)
                next_pred = model.predict(np.array([noisy_sequence]), verbose=0)[0][0]
                sim_predictions.append(next_pred)
                sequence = np.append(sequence[1:], next_pred).reshape(-1, 1)
            
            all_predictions.append(sim_predictions)
        
        # Просек низ сите симулации
        avg_predictions = np.mean(all_predictions, axis=0)
        
        # Стандардна девијација за confidence intervals
        std_predictions = np.std(all_predictions, axis=0)
        
        print(f"[ИНФО] Monte Carlo завршен - станд. девијација: {std_predictions.mean():.6f}")
        
        return avg_predictions

# ========== КОНТЕКСТ КЛАСА ==========

class CryptocurrencyPredictor:
    """Контекст класа која користи различни стратегии"""
    
    def __init__(
        self,
        symbol: str,
        data_loader: DataLoaderStrategy,
        model_builder: ModelBuilderStrategy,
        trainer: TrainerStrategy,
        predictor: PredictorStrategy,
        config: Optional[ModelConfig] = None
    ):
        self.symbol = symbol.upper()
        self.data_loader = data_loader
        self.model_builder = model_builder
        self.trainer = trainer
        self.predictor = predictor
        self.config = config or ModelConfig()
        
        self.scaler = MinMaxScaler(feature_range=(0, 1))
        self.model = None
        self.metrics = {}
        self.last_price = 0.0
        self.predictions = []
    
    def run_pipeline(self, df: pd.DataFrame) -> Dict[str, Any]:
        """Изврши целата пајплајна на анализа"""
        try:
            # 1. Вчитај податоци
            prices = self._load_data(df)
            if prices is None:
                return self._create_error_result("Податоците не се валидни")
            
            # 2. Подготви податоци
            X_train, X_test, y_train, y_test = self._prepare_data(prices)
            
            # 3. Изгради и тренирај модел
            self.model, self.metrics = self._train_model(X_train, X_test, y_train, y_test)
            
            # 4. Направи предвидување
            self.predictions = self._make_predictions(X_train)
            
            # 5. Пакетирај резултати
            result = self._package_results()
            
            return result
            
        except Exception as e:
            return self._create_error_result(str(e))
    
    def _load_data(self, df: pd.DataFrame) -> Optional[np.ndarray]:
        """Вчитај податоци користејќи стратегија"""
        return self.data_loader.load_data(df, self.symbol)
    
    def _prepare_data(self, prices: np.ndarray) -> Tuple[np.ndarray, np.ndarray, np.ndarray, np.ndarray]:
        """Подготви податоци за тренирање"""
        print(f"[ИНФО] Подготовка на податоци...")
        
        # Скалирај ги податоците
        scaled_prices = self.scaler.fit_transform(prices)
        
        # Креирај секвенци
        X, y = self.data_loader.prepare_sequences(scaled_prices, self.config.lookback_period)
        
        # Подели на тренирање и тестирање
        split_idx = int(len(X) * (1 - self.config.test_split))
        X_train, X_test = X[:split_idx], X[split_idx:]
        y_train, y_test = y[:split_idx], y[split_idx:]
        
        self.last_price = float(prices[-1][0])
        
        print(f"[OK] Тренирање: {len(X_train)}, Тестирање: {len(X_test)}")
        
        return X_train, X_test, y_train, y_test
    
    def _train_model(
        self, 
        X_train: np.ndarray, 
        X_test: np.ndarray, 
        y_train: np.ndarray, 
        y_test: np.ndarray
    ) -> Tuple[tf.keras.Model, Dict[str, float]]:
        """Тренирај модел користејќи стратегија"""
        # Изгради модел
        input_shape = (X_train.shape[1], X_train.shape[2])
        model = self.model_builder.build_model(input_shape, self.config)
        
        # Тренирај модел
        return self.trainer.train_model(model, X_train, y_train, X_test, y_test, self.config)
    
    def _make_predictions(self, X_train: np.ndarray) -> np.ndarray:
        """Направи предвидување користејќи стратегија"""
        # Направи предвидување за 7 дена
        scaled_predictions = self.predictor.predict_future(self.model, X_train, steps=7)
        
        # Трансформирај назад во оригинална скала
        predictions = self.scaler.inverse_transform(scaled_predictions.reshape(-1, 1))
        
        return predictions.flatten()
    
    def _package_results(self) -> Dict[str, Any]:
        """Пакетирај ги резултатите"""
        trend = self._determine_trend()
        confidence = self._calculate_confidence()
        
        return {
            "symbol": self.symbol,
            "timestamp": datetime.now().isoformat(),
            "model_type": self.model_builder.__class__.__name__.replace('ModelBuilder', ''),
            "trainer_type": self.trainer.__class__.__name__.replace('Trainer', ''),
            "predictor_type": self.predictor.__class__.__name__.replace('Predictor', ''),
            "last_price": round(self.last_price, 4),
            "predicted_prices": [round(p, 4) for p in self.predictions],
            "predicted_price_1d": round(self.predictions[0], 4),
            "predicted_price_7d": round(float(np.mean(self.predictions)), 4),
            "metrics": {
                "rmse": round(self.metrics.get('rmse', 0), 6),
                "mape": round(self.metrics.get('mape', 0), 6),
                "r2": round(self.metrics.get('r2', 0), 6)
            },
            "trend": trend,
            "confidence_score": round(confidence, 4),
            "lookback_period": self.config.lookback_period,
            "status": "SUCCESS"
        }
    
    def _determine_trend(self) -> str:
        """Определи тренд базирано на предвидувањата"""
        if len(self.predictions) < 2:
            return "STABLE"
        
        # Анализа на трендот
        first_pred = self.predictions[0]
        last_pred = self.predictions[-1]
        current_price = self.last_price
        
        # Определи краток тренд (1 ден)
        if first_pred > current_price * 1.02:
            short_trend = "STRONG_UP"
        elif first_pred > current_price:
            short_trend = "UP"
        elif first_pred < current_price * 0.98:
            short_trend = "STRONG_DOWN"
        elif first_pred < current_price:
            short_trend = "DOWN"
        else:
            short_trend = "STABLE"
        
        # Определи долг тренд (7 дена)
        if last_pred > current_price * 1.1:
            long_trend = "VERY_BULLISH"
        elif last_pred > current_price * 1.05:
            long_trend = "BULLISH"
        elif last_pred < current_price * 0.9:
            long_trend = "VERY_BEARISH"
        elif last_pred < current_price * 0.95:
            long_trend = "BEARISH"
        else:
            long_trend = "SIDEWAYS"
        
        return f"{short_trend}_{long_trend}"
    
    def _calculate_confidence(self) -> float:
        """Пресметај confidence score базирано на метриките"""
        mape = self.metrics.get('mape', 1.0)
        r2 = self.metrics.get('r2', 0.0)
        
        # Основан на MAPE (ниска грешка = висок confidence)
        mape_confidence = max(0, 1 - min(mape, 1.0))
        
        # Основан на R² (добро прилагодување = висок confidence)
        r2_confidence = max(0, min(r2, 1.0))
        
        # Комбинирај (60% MAPE, 40% R²)
        total_confidence = (mape_confidence * 0.6 + r2_confidence * 0.4)
        
        return total_confidence
    
    def _create_error_result(self, error_message: str) -> Dict[str, Any]:
        """Креирај резултат за грешка"""
        return {
            "symbol": self.symbol,
            "timestamp": datetime.now().isoformat(),
            "status": "ERROR",
            "error_message": error_message,
            "model_type": self.model_builder.__class__.__name__.replace('ModelBuilder', ''),
            "last_price": 0.0,
            "predicted_prices": [],
            "metrics": {},
            "trend": "UNKNOWN"
        }

# ========== ФАБРИКА ==========

class PredictorFactory:
    """Фабрика за креирање на CryptocurrencyPredictor со различни стратегии"""
    
    @staticmethod
    def create_predictor(
        symbol: str,
        model_type: str = "LSTM",
        trainer_type: str = "STANDARD",
        predictor_type: str = "STANDARD",
        config: Optional[ModelConfig] = None
    ) -> CryptocurrencyPredictor:
        """Креирај предвидувач со специфицирани стратегии"""
        
        # Избери стратегија за градење на модел
        model_builder = PredictorFactory._create_model_builder(model_type)
        
        # Избери стратегија за тренирање
        trainer = PredictorFactory._create_trainer(trainer_type)
        
        # Избери стратегија за предвидување
        predictor = PredictorFactory._create_predictor(predictor_type)
        
        # Креирај предвидувач
        return CryptocurrencyPredictor(
            symbol=symbol,
            data_loader=CryptocurrencyDataLoader(),
            model_builder=model_builder,
            trainer=trainer,
            predictor=predictor,
            config=config
        )
    
    @staticmethod
    def _create_model_builder(model_type: str) -> ModelBuilderStrategy:
        """Креирај стратегија за градење модел"""
        model_type = model_type.upper()
        
        if model_type == "GRU":
            return GRUModelBuilder()
        elif model_type == "BIDIRECTIONAL_LSTM":
            return BidirectionalLSTMModelBuilder()
        elif model_type == "LSTM_ADVANCED":
            return LSTMModelBuilder()
        else:  # Стандарден LSTM
            return LSTMModelBuilder()
    
    @staticmethod
    def _create_trainer(trainer_type: str) -> TrainerStrategy:
        """Креирај стратегија за тренирање"""
        trainer_type = trainer_type.upper()
        
        if trainer_type == "ADVANCED":
            return AdvancedTrainer()
        else:  # Стандарден
            return StandardTrainer()
    
    @staticmethod
    def _create_predictor(predictor_type: str) -> PredictorStrategy:
        """Креирај стратегија за предвидување"""
        predictor_type = predictor_type.upper()
        
        if predictor_type == "MONTE_CARLO":
            return MonteCarloPredictor(n_simulations=50)
        else:  # Стандарден
            return StandardPredictor()

# ========== ПРИКАЗУВАЧ НА РЕЗУЛТАТИ ==========

class ResultPresenter:
    """Класа за прикажување и зачувување на резултатите"""
    
    def __init__(self, output_file: str):
        self.output_file = output_file
    
    def display_results(self, results: Dict[str, Any]):
        """Прикажи ги резултатите на конзола"""
        print(f"\n{'='*60}")
        print(f"РЕЗУЛТАТИ ЗА {results['symbol']}")
        print(f"{'='*60}")
        
        print(f"Модел: {results['model_type']}")
        print(f"Тренер: {results['trainer_type']}")
        print(f"Предвидувач: {results['predictor_type']}")
        print(f"Време: {results['timestamp']}")
        print(f"Статус: {results['status']}")
        
        if results['status'] == 'SUCCESS':
            print(f"\nЦЕНИ:")
            print(f"  Тековна цена: ${results['last_price']}")
            print(f"  Предвидена за 1 ден: ${results['predicted_price_1d']}")
            print(f"  Просечна за 7 дена: ${results['predicted_price_7d']}")
            
            print(f"\nМЕТРИКИ:")
            metrics = results['metrics']
            print(f"  RMSE: {metrics.get('rmse', 0):.4f}")
            print(f"  MAPE: {metrics.get('mape', 0):.4%}")
            print(f"  R²: {metrics.get('r2', 0):.4f}")
            
            print(f"\nАНАЛИЗА:")
            print(f"  Тренд: {results['trend']}")
            print(f"  Confidence: {results['confidence_score']:.1%}")
            
            print(f"\nПРЕДВИДУВАЊА ЗА 7 ДЕНА:")
            for i, price in enumerate(results['predicted_prices'], 1):
                change_pct = ((price - results['last_price']) / results['last_price']) * 100
                print(f"  Ден {i}: ${price:.2f} ({change_pct:+.2f}%)")
        else:
            print(f"\nГРЕШКА: {results['error_message']}")
        
        print(f"{'='*60}\n")
    
    def save_to_json(self, results: Dict[str, Any]):
        """Зачувај ги резултатите во JSON датотека"""
        try:
            # Вчитај постоечки податоци ако постојат
            if os.path.exists(self.output_file):
                with open(self.output_file, 'r', encoding='utf-8') as f:
                    all_data = json.load(f)
            else:
                all_data = {}
            
            # Додади нови резултати
            symbol = results['symbol']
            if symbol not in all_data:
                all_data[symbol] = []
            
            all_data[symbol].append(results)
            
            # Зачувај
            with open(self.output_file, 'w', encoding='utf-8') as f:
                json.dump(all_data, f, indent=2, ensure_ascii=False)
            
            print(f"[OK] Резултатите се зачувани во {self.output_file}")
            
        except Exception as e:
            print(f"[ГРЕШКА] Не можам да зачувам во JSON: {e}")

# ========== ГЛАВНА ФУНКЦИЈА ==========

def main():
    """Главна функција на апликацијата"""
    # Парсирај аргументи
    if len(sys.argv) < 3:
        print("[ГРЕШКА] Користи: python lstm_model_refactored.py SYMBOL CSV_FILE [MODEL_TYPE] [TRAINER_TYPE] [PREDICTOR_TYPE]")
        print("Пример: python lstm_model_refactored.py BTC end_results.csv LSTM STANDARD STANDARD")
        print("        python lstm_model_refactored.py BTC end_results.csv GRU ADVANCED MONTE_CARLO")
        sys.exit(1)
    
    symbol = sys.argv[1]
    csv_file = sys.argv[2]
    
    # Дополнителни аргументи
    model_type = sys.argv[3] if len(sys.argv) > 3 else "LSTM"
    trainer_type = sys.argv[4] if len(sys.argv) > 4 else "STANDARD"
    predictor_type = sys.argv[5] if len(sys.argv) > 5 else "STANDARD"
    
    # Конфигурација
    config = ModelConfig()
    if trainer_type.upper() == "ADVANCED":
        config = ModelConfig.create_advanced_config()
    
    print(f"\n{'='*60}")
    print(f"КРИПТО АНАЛИЗА СО {model_type.upper()} МОДЕЛ")
    print(f"Симбол: {symbol}")
    print(f"Податоци: {csv_file}")
    print(f"Тренер: {trainer_type}")
    print(f"Предвидувач: {predictor_type}")
    print(f"{'='*60}\n")
    
    try:
        # Вчитај CSV
        df = pd.read_csv(csv_file)
        
        # Креирај предвидувач преку фабрика
        predictor = PredictorFactory.create_predictor(
            symbol=symbol,
            model_type=model_type,
            trainer_type=trainer_type,
            predictor_type=predictor_type,
            config=config
        )
        
        # Изврши анализа
        results = predictor.run_pipeline(df)
        
        # Прикажи резултати
        presenter = ResultPresenter("lstm_predictions_refactored.json")
        presenter.display_results(results)
        
        # Зачувај резултати
        if results['status'] == 'SUCCESS':
            presenter.save_to_json(results)
        
        print(f"[OK] {symbol} - УСПЕШНО ЗАВРШЕНО!")
        print(f"{'='*60}\n")
        
        sys.exit(0)
        
    except FileNotFoundError:
        print(f"[ГРЕШКА] CSV датотеката не постои: {csv_file}")
        sys.exit(1)
    except pd.errors.EmptyDataError:
        print(f"[ГРЕШКА] CSV датотеката е празна")
        sys.exit(1)
    except Exception as e:
        print(f"\n[ГРЕШКА] {str(e)}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == "__main__":
    main()
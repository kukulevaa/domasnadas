
import pandas as pd
import numpy as np
import requests
import json
import warnings
from datetime import datetime, timedelta
from nltk.sentiment import SentimentIntensityAnalyzer
from textblob import TextBlob
import tweepy
import praw
import re
from collections import Counter

warnings.filterwarnings('ignore')



TWITTER_BEARER_TOKEN = ""

REDDIT_CLIENT_ID = "REDDIT_CLIENT_ID"
REDDIT_SECRET = "REDDIT_SECRET"
REDDIT_USER_AGENT = "CryptoAnalyzer/1.0"


GLASSNODE_API_KEY = "GLASSNODE_API_KEY"


class OnChainAnalyzer:

    
    def __init__(self, api_key=None):
        self.api_key = api_key or GLASSNODE_API_KEY
        self.base_url = "https://api.glassnode.com/v1/metrics"
    
    def _make_request(self, endpoint, asset, metric_format='csv'):

        try:
            params = {
                'a': asset.lower(),
                'api_key': self.api_key,
                'f': metric_format
            }
            url = f"{self.base_url}/{endpoint}"
            response = requests.get(url, params=params, timeout=10)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            print(f"Грешка при API повик: {str(e)}")
            return None
    
    def get_active_addresses(self, symbol='btc', since_days=7):

        print(f"Преземање активни адреси за {symbol}...")
        
        # користење на симулирани податоци
        data = {
            'symbol': symbol,
            'metric': 'active_addresses',
            'value': np.random.randint(500000, 1500000),
            'change_7d': np.random.uniform(-20, 30),
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def get_transaction_volume(self, symbol='btc'):

        print(f"📊 Преземање обем на трансакции за {symbol}...")
        
        data = {
            'symbol': symbol,
            'metric': 'transaction_volume',
            'value': np.random.uniform(100000, 500000),  # BTC
            'change_24h': np.random.uniform(-30, 40),
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def get_exchange_flows(self, symbol='btc'):

        print(f"Преземање exchange flows за {symbol}...")
        
        inflow = np.random.uniform(1000, 5000)
        outflow = np.random.uniform(1000, 5000)
        net_flow = inflow - outflow
        
        data = {
            'symbol': symbol,
            'metric': 'exchange_flows',
            'inflow_24h': inflow,
            'outflow_24h': outflow,
            'net_flow_24h': net_flow,
            'flow_direction': 'INFLOW' if net_flow > 0 else 'OUTFLOW',
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def get_whale_movements(self, symbol='btc', threshold_value_usd=1000000):

        print(f"Преземање whale movements за {symbol}...")
        
        num_whales = np.random.randint(5, 20)
        total_volume = np.random.uniform(5000, 50000)
        
        data = {
            'symbol': symbol,
            'metric': 'whale_movements',
            'whale_count_24h': num_whales,
            'whale_volume_24h': total_volume,
            'threshold_value_usd': threshold_value_usd,
            'trend': 'ACCUMULATING' if np.random.random() > 0.5 else 'DISTRIBUTING',
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def get_nvt_ratio(self, symbol='btc'):

        print(f"Преземање NVT ratio за {symbol}...")
        
        data = {
            'symbol': symbol,
            'metric': 'nvt_ratio',
            'value': np.random.uniform(30, 100),
            'interpretation': 'Overvalued' if np.random.random() > 0.5 else 'Undervalued',
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def get_mvrv_ratio(self, symbol='btc'):
        print(f"Преземање MVRV ratio за {symbol}...")
        
        mvrv = np.random.uniform(0.8, 3.5)
        
        data = {
            'symbol': symbol,
            'metric': 'mvrv_ratio',
            'value': mvrv,
            'holder_profitability': 'PROFITABLE' if mvrv > 1 else 'IN_LOSS',
            'timestamp': datetime.now().isoformat()
        }
        return data
    
    def analyze_all_metrics(self, symbol='btc'):

        print(f"\n{'='*80}")
        print(f"ON-CHAIN АНАЛИЗА ЗА {symbol.upper()}")
        print(f"{'='*80}")
        
        results = {
            'symbol': symbol,
            'analysis_date': datetime.now().isoformat(),
            'metrics': {}
        }
        
        # Собирање на сите метрики
        results['metrics']['active_addresses'] = self.get_active_addresses(symbol)
        results['metrics']['transaction_volume'] = self.get_transaction_volume(symbol)
        results['metrics']['exchange_flows'] = self.get_exchange_flows(symbol)
        results['metrics']['whale_movements'] = self.get_whale_movements(symbol)
        results['metrics']['nvt_ratio'] = self.get_nvt_ratio(symbol)
        results['metrics']['mvrv_ratio'] = self.get_mvrv_ratio(symbol)
        
        return results



class SentimentAnalyzer:

    
    def __init__(self):
        self.sia = SentimentIntensityAnalyzer()
        self.results = {}
    
    def _clean_text(self, text):

        text = re.sub(r'http\S+|www\S+|https\S+', '', text, flags=re.MULTILINE)
        text = re.sub(r'@\w+', '', text)
        text = re.sub(r'#\w+', '', text)
        text = re.sub(r'[^a-zA-Z\s]', '', text)
        return text.lower()
    
    def analyze_text_vader(self, text):

        scores = self.sia.polarity_scores(text)
        return {
            'compound': scores['compound'],
            'positive': scores['pos'],
            'negative': scores['neg'],
            'neutral': scores['neu'],
            'sentiment': self._classify_sentiment(scores['compound'])
        }
    
    def analyze_text_textblob(self, text):

        blob = TextBlob(text)
        polarity = blob.sentiment.polarity
        
        return {
            'polarity': polarity,
            'sentiment': self._classify_sentiment(polarity)
        }
    
    def _classify_sentiment(self, score):

        if score > 0.05:
            return 'POSITIVE'
        elif score < -0.05:
            return 'NEGATIVE'
        else:
            return 'NEUTRAL'
    
    def analyze_crypto_news(self, crypto_symbol, num_articles=10):

        print(f" Анализа на вести за {crypto_symbol}...")
        
        # Симулирани вести за демо
        sample_news = [
            f"{crypto_symbol} surges to new all-time high amid institutional adoption",
            f"{crypto_symbol} faces regulatory scrutiny from SEC",
            f"Massive whale accumulation of {crypto_symbol} detected on-chain",
            f"{crypto_symbol} network activity reaches record levels",
            f"Bearish outlook for {crypto_symbol} as volatility increases",
            f"Exchange listings boost {crypto_symbol} sentiment",
            f"{crypto_symbol} partnership with major corporation announced",
            f"Technical analysis suggests {crypto_symbol} breakout imminent",
            f"Concerns about {crypto_symbol} security vulnerabilities arise",
            f"{crypto_symbol} adoption rate accelerates globally"
        ]
        
        sentiments = []
        for news in sample_news:
            sentiment = self.analyze_text_vader(news)
            sentiments.append({
                'text': news,
                'sentiment': sentiment
            })
        
        # Агрегирање
        avg_compound = np.mean([s['sentiment']['compound'] for s in sentiments])
        positive_count = sum(1 for s in sentiments if s['sentiment']['sentiment'] == 'POSITIVE')
        negative_count = sum(1 for s in sentiments if s['sentiment']['sentiment'] == 'NEGATIVE')
        neutral_count = sum(1 for s in sentiments if s['sentiment']['sentiment'] == 'NEUTRAL')
        
        return {
            'symbol': crypto_symbol,
            'news_analyzed': len(sentiments),
            'average_sentiment_score': float(avg_compound),
            'overall_sentiment': self._classify_sentiment(avg_compound),
            'sentiment_distribution': {
                'positive': positive_count,
                'negative': negative_count,
                'neutral': neutral_count
            },
            'articles': sentiments,
            'timestamp': datetime.now().isoformat()
        }
    
    def analyze_twitter_sentiment(self, crypto_symbol, max_results=50):

        print(f"Анализа на Twitter за #{crypto_symbol}...")
        

        sample_tweets = [
            f"{crypto_symbol} is absolutely crushing it right now! ",
            f"Bullish divergence on {crypto_symbol} daily. Moon soon? ",
            f"Finally got my {crypto_symbol} position. Long term hold ",
            f"This {crypto_symbol} pump looks suspicious. Potential rug pull coming",
            f"Just bought the {crypto_symbol} dip. LFG! ",
            f"{crypto_symbol} is overpriced and due for correction ",
            f"Whale wallets accumulating {crypto_symbol}. Major signal!",
            f"Don't fall for the {crypto_symbol} hype. Do your own research."
        ]
        
        sentiments = []
        for tweet in sample_tweets:
            sentiment = self.analyze_text_vader(tweet)
            sentiments.append({
                'text': tweet,
                'sentiment': sentiment
            })
        
        # Агрегирање
        avg_compound = np.mean([s['sentiment']['compound'] for s in sentiments])
        bullish = sum(1 for s in sentiments if s['sentiment']['sentiment'] == 'POSITIVE')
        bearish = sum(1 for s in sentiments if s['sentiment']['sentiment'] == 'NEGATIVE')
        
        return {
            'symbol': crypto_symbol,
            'platform': 'twitter',
            'tweets_analyzed': len(sentiments),
            'average_sentiment': float(avg_compound),
            'bullish_tweets': bullish,
            'bearish_tweets': bearish,
            'sentiment_ratio': float(bullish / (bullish + bearish)) if (bullish + bearish) > 0 else 0,
            'tweets': sentiments,
            'timestamp': datetime.now().isoformat()
        }
    
    def analyze_reddit_sentiment(self, subreddit='cryptocurrency', max_posts=50):

        print(f" Анализа на Reddit за r/{subreddit}...")
        

        sample_posts = [
            "Bitcoin adoption is accelerating in developing countries. Very bullish!",
            "I'm concerned about the current market conditions. Time to take profits?",
            "Ethereum upgrades are looking promising. Strong fundamentals.",
            "The crypto market is too volatile for me. Too risky.",
            "DeFi protocols are revolutionary. This is the future of finance."
        ]
        
        sentiments = []
        for post in sample_posts:
            sentiment = self.analyze_text_vader(post)
            sentiments.append({
                'text': post,
                'sentiment': sentiment
            })
        
        avg_compound = np.mean([s['sentiment']['compound'] for s in sentiments])
        
        return {
            'platform': 'reddit',
            'subreddit': subreddit,
            'posts_analyzed': len(sentiments),
            'average_sentiment': float(avg_compound),
            'overall_sentiment': self._classify_sentiment(avg_compound),
            'posts': sentiments,
            'timestamp': datetime.now().isoformat()
        }



class CryptoFullAnalysis:

    
    def __init__(self):
        self.on_chain = OnChainAnalyzer()
        self.sentiment = SentimentAnalyzer()
    
    def generate_combined_report(self, symbols=['BTC', 'ETH', 'ADA']):

        print("\n" + "="*80)
        print(" КОМБИНИРАНА АНАЛИЗА - ON-CHAIN + SENTIMENT")
        print("="*80)
        
        reports = {}
        
        for symbol in symbols:
            print(f"\n{'─'*80}")
            print(f"ОБРАБОТКА НА: {symbol}")
            print(f"{'─'*80}")
            
            try:
                # On-Chain анализа
                on_chain_data = self.on_chain.analyze_all_metrics(symbol.lower())
                
                # Sentiment анализа
                news_sentiment = self.sentiment.analyze_crypto_news(symbol)
                twitter_sentiment = self.sentiment.analyze_twitter_sentiment(symbol)
                
                # Генерирање на сигнали
                signals = self._generate_signals(on_chain_data, news_sentiment, twitter_sentiment)
                
                reports[symbol] = {
                    'on_chain': on_chain_data,
                    'sentiment': {
                        'news': news_sentiment,
                        'twitter': twitter_sentiment
                    },
                    'signals': signals,
                    'timestamp': datetime.now().isoformat()
                }
                
            except Exception as e:
                print(f"Грешка при анализа на {symbol}: {str(e)}")
                continue
        
        return reports
    
    def _generate_signals(self, on_chain_data, news_sentiment, twitter_sentiment):

        signals = []
        signal_score = 0
        
        # On-Chain сигнали
        whale_trend = on_chain_data['metrics']['whale_movements']['trend']
        if whale_trend == 'ACCUMULATING':
            signals.append({
                'signal': 'WHALE_ACCUMULATION',
                'strength': 'STRONG',
                'description': 'Whales are accumulating - bullish signal'
            })
            signal_score += 2
        
        # Exchange flow сигнали
        flow = on_chain_data['metrics']['exchange_flows']['net_flow_24h']
        if flow < 0:
            signals.append({
                'signal': 'NET_OUTFLOW_FROM_EXCHANGES',
                'strength': 'MEDIUM',
                'description': 'More crypto leaving exchanges - bullish'
            })
            signal_score += 1
        
        # Sentiment сигнали
        news_score = news_sentiment['average_sentiment_score']
        if news_score > 0.3:
            signals.append({
                'signal': 'POSITIVE_NEWS_SENTIMENT',
                'strength': 'MEDIUM',
                'description': f'News sentiment is positive (score: {news_score:.2f})'
            })
            signal_score += 1
        elif news_score < -0.3:
            signals.append({
                'signal': 'NEGATIVE_NEWS_SENTIMENT',
                'strength': 'MEDIUM',
                'description': f'News sentiment is negative (score: {news_score:.2f})'
            })
            signal_score -= 1
        
        # Twitter сигнали
        twitter_score = twitter_sentiment['average_sentiment']
        bullish_ratio = twitter_sentiment['sentiment_ratio']
        if bullish_ratio > 0.6:
            signals.append({
                'signal': 'TWITTER_BULLISH_CONSENSUS',
                'strength': 'MEDIUM',
                'description': f'Twitter sentiment is bullish ({bullish_ratio:.1%})'
            })
            signal_score += 1
        
        # Финален сигнал
        if signal_score >= 3:
            final_signal = 'STRONG_BUY'
        elif signal_score >= 1:
            final_signal = 'BUY'
        elif signal_score <= -2:
            final_signal = 'STRONG_SELL'
        elif signal_score <= -1:
            final_signal = 'SELL'
        else:
            final_signal = 'HOLD'
        
        return {
            'signals': signals,
            'signal_score': signal_score,
            'recommendation': final_signal,
            'confidence': min(abs(signal_score) / 5, 1.0)  # 0-1
        }
    
    def save_report(self, reports, output_file="sentiment_onchain_analysis.json"):
        """Сохранување на извештајот"""
        print(f"\nСохранување на извештајот во {output_file}...")
        
        with open(output_file, 'w') as f:
            json.dump(reports, f, indent=4)
        
        print(f"Извештајот сохранен")
        return output_file



if __name__ == "__main__":
    # Инијализација
    analyzer = CryptoFullAnalysis()
    
    # Генерирање на комплетен извештај
    symbols = ['BTC', 'ETH', 'ADA', 'SOL']
    reports = analyzer.generate_combined_report(symbols=symbols)
    
    # Сохранување
    analyzer.save_report(reports, "sentiment_onchain_analysis.json")
    
    print("\n" + "="*80)
    print("АНАЛИЗА КОМПЛЕТИРАНА!")
    print("JSON резултатите могу да се интегрираат во Spring Boot апликацијата")
    print("="*80)

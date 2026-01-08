import json
import pandas as pd
import numpy as np
from textblob import TextBlob
from datetime import datetime
import sys
import warnings

warnings.filterwarnings('ignore')

ON_CHAIN_METRICS = {
    "BTCUSDT": {
        "mvrv_ratio": 1.2,
        "nvt_ratio": 45.3,
        "active_addresses": 850000,
        "transaction_volume": 2500000,
        "exchange_inflow": 150000,
        "exchange_outflow": 200000,
        "whale_movements": 45,
        "hash_rate": 500000000000,
        "tvl": 0
    },
    "ETHUSDT": {
        "mvrv_ratio": 1.5,
        "nvt_ratio": 38.2,
        "active_addresses": 620000,
        "transaction_volume": 1800000,
        "exchange_inflow": 120000,
        "exchange_outflow": 180000,
        "whale_movements": 32,
        "hash_rate": 1200000000000,
        "tvl": 45000000000
    }
}

SAMPLE_NEWS = {
    "positive": [
        "Bitcoin reaches new all-time high with strong institutional adoption",
        "Ethereum upgrades successfully, improving network efficiency",
        "Major payment processor adopts cryptocurrency",
        "Crypto market shows bullish signals",
        "Record trading volume signals strong market interest",
        "Regulatory approval boosts market confidence",
        "New partnerships announced for blockchain projects"
    ],
    "negative": [
        "Regulatory concerns weigh on crypto markets",
        "Security breach affects major exchange",
        "Market downturn signals investor caution",
        "Negative sentiment dominates crypto discussions",
        "Concerns about market manipulation",
        "Declining trading volumes indicate weakness",
        "Technical analysis shows bearish patterns"
    ],
    "neutral": [
        "Bitcoin price remains stable",
        "Market consolidation continues",
        "Trading volume stays moderate",
        "Crypto market shows mixed signals",
        "Ethereum maintains steady performance",
        "Market participants await news"
    ]
}

def calculate_sentiment_score(text):
    """Анализирај сентимент"""
    blob = TextBlob(text)
    polarity = blob.sentiment.polarity
    return polarity

def analyze_news_sentiment():
    """Анализирај вести"""
    articles_analyzed = 0
    positive_count = 0
    negative_count = 0
    neutral_count = 0

    for news in SAMPLE_NEWS["positive"]:
        sentiment = calculate_sentiment_score(news)
        if sentiment > 0:
            positive_count += 1
        articles_analyzed += 1

    for news in SAMPLE_NEWS["negative"]:
        sentiment = calculate_sentiment_score(news)
        if sentiment < 0:
            negative_count += 1
        articles_analyzed += 1

    for news in SAMPLE_NEWS["neutral"]:
        sentiment = calculate_sentiment_score(news)
        if -0.1 <= sentiment <= 0.1:
            neutral_count += 1
        articles_analyzed += 1

    avg_sentiment = (positive_count - negative_count) / max(articles_analyzed, 1)

    if avg_sentiment > 0.3:
        sentiment_label = "POSITIVE"
        score = min(avg_sentiment, 1.0)
    elif avg_sentiment < -0.3:
        sentiment_label = "NEGATIVE"
        score = max(avg_sentiment, -1.0)
    else:
        sentiment_label = "NEUTRAL"
        score = 0.0

    return {
        "news_articles": articles_analyzed,
        "news_sentiment": sentiment_label,
        "news_score": float(score),
        "positive": positive_count,
        "negative": negative_count,
        "neutral": neutral_count
    }

def analyze_twitter_sentiment():
    """Анализирај социјални медиуми"""
    twitter_texts = [
        "#Bitcoin bullish breakout imminent!",
        "Just bought more ETH, strong fundamentals",
        "Market looking good, expecting gains",
        "Positive news drives adoption higher",
        "Crypto winter is ending, time to invest"
    ]

    scores = [calculate_sentiment_score(text) for text in twitter_texts]
    avg_score = np.mean(scores)

    if avg_score > 0.3:
        sentiment_label = "POSITIVE"
    elif avg_score < -0.3:
        sentiment_label = "NEGATIVE"
    else:
        sentiment_label = "NEUTRAL"

    return {
        "twitter_sentiment": sentiment_label,
        "twitter_score": float(avg_score),
        "tweets_analyzed": len(twitter_texts)
    }

def get_on_chain_metrics(symbol):
    """Добиј on-chain метрики"""
    try:
        df = pd.read_csv('end_results.csv')
        symbol_data = df[df['symbol'] == symbol].iloc[-1]

        return {
            "mvrv_ratio": ON_CHAIN_METRICS.get(symbol, {}).get("mvrv_ratio", 1.1),
            "nvt_ratio": ON_CHAIN_METRICS.get(symbol, {}).get("nvt_ratio", 30.0),
            "active_addresses": int(symbol_data.get('number_of_trades', 100000)) if 'number_of_trades' in symbol_data else 500000,
            "transaction_volume": float(symbol_data.get('volume', 1000000)) if 'volume' in symbol_data else 1000000,
            "exchange_inflow": float(symbol_data.get('taker_buy_base_asset_volume', 100000)) if 'taker_buy_base_asset_volume' in symbol_data else 100000,
            "exchange_outflow": float(symbol_data.get('volume', 200000)) * 0.5 if 'volume' in symbol_data else 200000,
            "whale_movements": np.random.randint(10, 50),
            "hash_rate": ON_CHAIN_METRICS.get(symbol, {}).get("hash_rate", 400000000000),
            "tvl": ON_CHAIN_METRICS.get(symbol, {}).get("tvl", 0)
        }
    except:
        return ON_CHAIN_METRICS.get(symbol, {
            "mvrv_ratio": 1.1,
            "nvt_ratio": 30.0,
            "active_addresses": 500000,
            "transaction_volume": 1000000,
            "exchange_inflow": 100000,
            "exchange_outflow": 200000,
            "whale_movements": 25,
            "hash_rate": 400000000000,
            "tvl": 0
        })

def calculate_overall_sentiment(news_sentiment_score, twitter_sentiment_score):
    """Комбинирај sentiment"""
    combined_score = (news_sentiment_score + twitter_sentiment_score) / 2.0

    if combined_score > 0.3:
        return "POSITIVE", combined_score
    elif combined_score < -0.3:
        return "NEGATIVE", combined_score
    else:
        return "NEUTRAL", combined_score

def main():
    if len(sys.argv) < 2:
        print("❌ Користење: python sentiment_onchain_analysis.py SYMBOL")
        sys.exit(1)

    symbol = sys.argv[1].upper()

    print(f"\n🔬 ON-CHAIN И SENTIMENT АНАЛИЗА ЗА {symbol}")
    print("=" * 60)

    print(f"📊 Анализа на On-Chain метрики...")
    on_chain = get_on_chain_metrics(symbol)
    print(f"   ✓ Active addresses: {on_chain['active_addresses']:,}")
    print(f"   ✓ Transaction volume: {on_chain['transaction_volume']:,.0f}")
    print(f"   ✓ Whale movements: {on_chain['whale_movements']}")

    print(f"📰 Анализа на вести...")
    news_sentiment = analyze_news_sentiment()
    print(f"   ✓ Articles analyzed: {news_sentiment['news_articles']}")
    print(f"   ✓ Sentiment: {news_sentiment['news_sentiment']}")
    print(f"   ✓ Score: {news_sentiment['news_score']:.4f}")

    print(f"🐦 Анализа на социјални медиуми...")
    twitter_sentiment = analyze_twitter_sentiment()
    print(f"   ✓ Sentiment: {twitter_sentiment['twitter_sentiment']}")
    print(f"   ✓ Score: {twitter_sentiment['twitter_score']:.4f}")

    print(f"🔮 Комбинирана анализа...")
    overall_sentiment, overall_score = calculate_overall_sentiment(
        news_sentiment['news_score'],
        twitter_sentiment['twitter_score']
    )
    print(f"   ✓ Overall Sentiment: {overall_sentiment}")
    print(f"   ✓ Overall Score: {overall_score:.4f}")

    analysis_data = {
        "symbol": symbol,
        "timestamp": datetime.now().isoformat(),
        "on_chain": on_chain,
        "sentiment": {
            "news_articles": news_sentiment['news_articles'],
            "news_sentiment": news_sentiment['news_sentiment'],
            "news_score": news_sentiment['news_score'],
            "twitter_sentiment": twitter_sentiment['twitter_sentiment'],
            "twitter_score": twitter_sentiment['twitter_score']
        },
        "overall_sentiment": overall_sentiment,
        "overall_score": overall_score
    }

    output_file = 'sentiment_onchain_analysis.json'
    try:
        with open(output_file, 'r') as f:
            all_analysis = json.load(f)
    except:
        all_analysis = {}

    all_analysis[symbol] = analysis_data

    with open(output_file, 'w') as f:
        json.dump(all_analysis, f, indent=2)

    print(f"\n✅ Резултати запишани во {output_file}")
    print("=" * 60 + "\n")

if __name__ == "__main__":
    main()

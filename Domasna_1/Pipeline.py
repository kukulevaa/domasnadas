from concurrent.futures import ThreadPoolExecutor


import requests
import pandas as pd
import time
from binance.client import Client
from datetime import datetime

CMC_API_KEY = "729000927f00474084bc0d13bc6aef35"
BINANCE_API_KEY = "um2vVTGY5TewJOfoDfjoCBxmLKD1cmwMaGlrND02FnMh0xmnI1W40AzFqJwzGdCV"
BINANCE_SECRET_KEY = "qcST360NXc2CP5mOclgANRTnxk7pUPTRRi1MKRZD2MSKhiRwKxVU6AsTvPLS7KhW"

client = Client(BINANCE_API_KEY, BINANCE_SECRET_KEY)

FILE_ALL = "site_podatoci.csv"
FILE_FILTER1 = "filter1.csv"
FILE_FILTER2 = "filter2.csv"


def filter1_get_top_1000():
    filter1_start = time.time()
    print("ФИЛТЕР 1 :\n")

    url = "https://pro-api.coinmarketcap.com/v1/cryptocurrency/listings/latest"
    headers = {"X-CMC_PRO_API_KEY": CMC_API_KEY}
    params = {"start": "1", "limit": "1000", "convert": "USD"}

    res = requests.get(url, headers=headers, params=params)
    data = res.json()["data"]

    symbols = [coin["symbol"] + "USDT" for coin in data]

    df = pd.DataFrame(symbols, columns=["symbol"])
    df.to_csv(FILE_FILTER1, index=False)

    filter1_time = time.time() - filter1_start

    print(f"Потребно време за извршување : {round(filter1_time, 2)} секунди\n")


def filter2_check_last_date():
    filter2_start = time.time()
    print("ФИЛТЕР 2: \n")

    df_filter1 = pd.read_csv(FILE_FILTER1)

    try:
        df_old = pd.read_csv(FILE_ALL)
    except:
        df_old = pd.DataFrame()

    filter2_data = []

    for symbol in df_filter1["symbol"]:
        if not df_old.empty and symbol in df_old["symbol"].values:
            last_date = df_old[df_old["symbol"] == symbol]["date"].max()
            status = "update_needed"
        else:
            last_date = None
            status = "new_symbol"

        filter2_data.append({
            "symbol": symbol,
            "last_date": last_date,
            "status": status,
            "need_update": True
        })

    df_filter2 = pd.DataFrame(filter2_data)
    df_filter2.to_csv(FILE_FILTER2, index=False)

    filter2_time = time.time() - filter2_start

    new_count = len(df_filter2[df_filter2['status'] == 'new_symbol'])
    update_count = len(df_filter2[df_filter2['status'] == 'update_needed'])

    print(f"Постојат {new_count} нови симболи, а на {update_count} им е потребно ажурирање")
    print(f"Потребно време за извршување : {round(filter2_time, 2)} секунди\n")

    return df_filter2


def download_symbol_data(row):
    symbol = row["symbol"]
    last_date = row["last_date"]
    status = row["status"]

    try:
        if status == "new_symbol" or pd.isna(last_date):
            start_date = "1 Jan 2015"
        else:
            last_dt = pd.to_datetime(last_date)
            start_date = (last_dt + pd.Timedelta(days=1)).strftime("%d %b %Y")

        klines = client.get_historical_klines(
            symbol,
            Client.KLINE_INTERVAL_1DAY,
            start_date
        )

        if not klines:
            return None

        try:
            ticker_24h = client.get_ticker(symbol=symbol)
        except:
            ticker_24h = None

        all_data = []
        for k in klines:
            data_point = {
                "symbol": symbol,
                "date": datetime.fromtimestamp(k[0] / 1000),
                "open": float(k[1]),
                "high": float(k[2]),
                "low": float(k[3]),
                "close": float(k[4]),
                "volume": float(k[5]),
                "quote_asset_volume": float(k[7]),
                "number_of_trades": int(k[8]),
                "taker_buy_base_asset_volume": float(k[9]),
                "taker_buy_quote_asset_volume": float(k[10])
            }

            if ticker_24h:
                data_point["price_24h_high"] = float(ticker_24h.get("high24h", 0))
                data_point["price_24h_low"] = float(ticker_24h.get("low24h", 0))
                data_point["volume_24h"] = float(ticker_24h.get("volume", 0))
                data_point["last_price"] = float(ticker_24h.get("lastPrice", 0))
                data_point["liquidity"] = float(ticker_24h.get("quoteVolume", 0))
            else:
                data_point["price_24h_high"] = None
                data_point["price_24h_low"] = None
                data_point["volume_24h"] = None
                data_point["last_price"] = None
                data_point["liquidity"] = None

            all_data.append(data_point)

        return pd.DataFrame(all_data)

    except Exception as e:
        return None


def filter3_download_missing():
    filter3_start = time.time()
    print("ФИЛТЕР 3 :\n")

    df_filter2 = pd.read_csv(FILE_FILTER2)
    all_data = []
    success_count = 0
    failed_count = 0

    max_workers = 5

    with ThreadPoolExecutor(max_workers=max_workers) as executor:
        futures_list = []

        for i, (_, row) in enumerate(df_filter2.iterrows()):
            future = executor.submit(download_symbol_data, row)
            futures_list.append((future, i))

        completed = 0
        for future, idx in futures_list:
            completed += 1
            result = future.result()

            symbol = df_filter2.iloc[idx]["symbol"]

            if result is not None:
                all_data.append(result)
                success_count += 1
            else:
                failed_count += 1

            time.sleep(0.1)

    if all_data:
        df_new = pd.concat(all_data, ignore_index=True)

        try:
            df_old = pd.read_csv(FILE_ALL)
            df_combined = pd.concat([df_old, df_new])
            df_combined = df_combined.drop_duplicates(subset=["symbol", "date"], keep="last")
        except:
            df_combined = df_new

        df_combined.sort_values(by=["symbol", "date"], inplace=True)

        df_combined.to_csv(FILE_ALL, index=False)



        filter3_time = time.time() - filter3_start
        print(f"\nПотребно време за извршување : {round(filter3_time, 2)} секунди\n")
        return df_combined

    else:
        filter3_time = time.time() - filter3_start
        print(f"Потребно време за извршување : {round(filter3_time, 2)} секунди\n")
        return pd.DataFrame()


def run_pipeline():
    pipeline_start = time.time()

    filter1_get_top_1000()
    filter2_check_last_date()
    df_result = filter3_download_missing()

    total_time = time.time() - pipeline_start

    print(f"\nВреме потребно за целосно филтрирање : {round(total_time, 2)} секунди \n")

    return df_result


if __name__ == "__main__":
    crypto_data = run_pipeline()
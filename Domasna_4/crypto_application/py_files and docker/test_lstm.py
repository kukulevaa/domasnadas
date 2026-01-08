#!/usr/bin/env python3
"""
TEST SKRIPTATA - Za debug na LSTM problem
"""

import sys
import pandas as pd

print("=" * 60)
print("TEST LSTM SKRIPTATA")
print("=" * 60)

print(f"\n[1] Argumenti:")
print(f"    - len(sys.argv): {len(sys.argv)}")
print(f"    - sys.argv: {sys.argv}")

if len(sys.argv) < 3:
    print("\n[ERROR] Nema argumenti!")
    print("Koristi: python test_lstm.py SYMBOL CSV_FILE")
    sys.exit(1)

symbol = sys.argv[1]
csv_file = sys.argv[2]

print(f"\n[2] Primeni argumenti:")
print(f"    - SYMBOL: {symbol}")
print(f"    - CSV_FILE: {csv_file}")

print(f"\n[3] Proverka CSV datoteka:")
import os
if os.path.exists(csv_file):
    print(f"    [OK] CSV postoi: {csv_file}")
    size = os.path.getsize(csv_file) / 1024
    print(f"    [OK] Golemina: {size:.2f} KB")
else:
    print(f"    [ERROR] CSV ne postoi: {csv_file}")
    sys.exit(1)

print(f"\n[4] Proverka pandas:")
try:
    df = pd.read_csv(csv_file)
    print(f"    [OK] CSV vchitan")
    print(f"    [OK] Redovi: {len(df)}")
    print(f"    [OK] Koloni: {list(df.columns)}")
except Exception as e:
    print(f"    [ERROR] Ne mozham da vchitam CSV: {e}")
    sys.exit(1)

print(f"\n[5] Proverka Symbol kolona:")
if 'Symbol' in df.columns:
    print(f"    [OK] Kolona 'Symbol' postoi")
elif 'symbol' in df.columns:
    print(f"    [OK] Kolona 'symbol' postoi")
else:
    print(f"    [ERROR] Nema 'Symbol' kolona!")
    sys.exit(1)

print(f"\n[6] Proverka simbol vo CSV:")
symbol_col = 'Symbol' if 'Symbol' in df.columns else 'symbol'
symbols = df[symbol_col].unique()
print(f"    [OK] Vkupno simboli: {len(symbols)}")

if symbol in symbols:
    print(f"    [OK] Simbol '{symbol}' pronajden!")
    count = len(df[df[symbol_col] == symbol])
    print(f"    [OK] Redovi za {symbol}: {count}")
else:
    print(f"    [ERROR] Simbol '{symbol}' NE postoi vo CSV!")
    print(f"    [INFO] Dostapni simboli (prvu 20):")
    for s in sorted(symbols)[:20]:
        print(f"           - {s}")
    sys.exit(1)

print(f"\n[7] Proverka TensorFlow:")
try:
    import tensorflow as tf
    print(f"    [OK] TensorFlow: {tf.__version__}")
except Exception as e:
    print(f"    [ERROR] TensorFlow problem: {e}")
    sys.exit(1)

print(f"\n[8] Proverka sklearn:")
try:
    from sklearn.preprocessing import MinMaxScaler
    print(f"    [OK] sklearn e instalirano")
except Exception as e:
    print(f"    [ERROR] sklearn problem: {e}")
    sys.exit(1)

print(f"\n" + "=" * 60)
print(f"[OK] SVE PROVERKI PROSLI!")
print(f"Sega mozhe da se treniraj LSTM za {symbol}")
print(f"=" * 60 + "\n")

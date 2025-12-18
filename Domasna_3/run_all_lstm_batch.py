#!/usr/bin/env python3

import os
import sys
import json
import subprocess
import time
from datetime import datetime

# ===== KONFIGURACIJA =====

DEFAULT_CSV_FILE = "C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\end_results.csv"
DEFAULT_OUTPUT_JSON = "C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\lstm_predictions.json"
PYTHON_SCRIPT = "C:\\Users\\Matea\\IdeaProjects\\Tech_analysis (2)\\Tech_analysis\\crypto-fullstack\\lstm_model_advanced_FULL.py"
# SPRING_BOOT_URL = "http://localhost:8080"
# SPRING_BOOT_HEALTH = f"{SPRING_BOOT_URL}/actuator/health"



class Colors:
    HEADER = '\033[95m'
    BLUE = '\033[94m'
    CYAN = '\033[96m'
    GREEN = '\033[92m'
    YELLOW = '\033[93m'
    RED = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'

def print_header(text):
    print(f"\n{Colors.HEADER}{Colors.BOLD}{'='*60}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{text}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{'='*60}{Colors.ENDC}\n")

def print_success(text):
    print(f"{Colors.GREEN}[OK] {text}{Colors.ENDC}")

def print_error(text):
    print(f"{Colors.RED}[ERROR] {text}{Colors.ENDC}")

def print_info(text):
    print(f"{Colors.CYAN}[INFO] {text}{Colors.ENDC}")

def print_step(text):
    print(f"{Colors.BLUE}[>>>] {text}{Colors.ENDC}")

# ===== FUNKCII =====

def read_csv_symbols(csv_file):
    """Prochitaj CSV i zemi симболи"""
    try:
        import pandas as pd
        print_info(f"Chitanje CSV datoteka: {csv_file}")

        if not os.path.exists(csv_file):
            print_error(f"CSV datoteka ne postoi: {csv_file}")
            return None

        df = pd.read_csv(csv_file)

        # Proverka dali ima 'Symbol' kolona
        if 'Symbol' not in df.columns and 'symbol' not in df.columns:
            print_error("CSV nema 'Symbol' kolona!")
            print_info(f"Koloni vo CSV: {list(df.columns)}")
            return None

        # Zemi gi site simboli
        symbol_column = 'Symbol' if 'Symbol' in df.columns else 'symbol'
        all_symbols = df[symbol_column].unique().tolist()

        print_success(f"Pronajdeni {len(all_symbols)} simboli vkupno")

        # Sortiraj alfabetski
        all_symbols = sorted(all_symbols)

        # Prikazi primeri
        if len(all_symbols) <= 30:
            print_info(f"Simboli: {', '.join(all_symbols)}")
        else:
            print_info(f"Simboli (prvu 30): {', '.join(all_symbols[:30])}")
            print_info(f"... i jos {len(all_symbols) - 30}")

        return all_symbols

    except ImportError:
        print_error("pandas ne e instaliran!")
        print_step("Instaliraj: pip install pandas")
        return None
    except Exception as e:
        print_error(f"Greska pri chitanje CSV: {e}")
        return None

def check_python_script(script_name):
    """Proverka  Python skripta"""
    if not os.path.exists(script_name):
        print_error(f"Python skriptata ne postoi: {script_name}")
        return False
    print_success(f"Python skriptata pronajdena: {script_name}")
    return True

def run_lstm_for_symbol(symbol, csv_file):
    """LSTM za eden simbol"""
    try:
        cmd = ["python", PYTHON_SCRIPT, symbol, csv_file]
        result = subprocess.run(cmd, capture_output=True, text=True, timeout=300)

        if result.returncode != 0:
            return False

        return True

    except subprocess.TimeoutExpired:
        return False
    except Exception as e:
        return False

def check_json_exists(json_file):
    """Proverka dali JSON datoteka e kreiranata"""
    if os.path.exists(json_file):
        size_kb = os.path.getsize(json_file) / 1024
        print_success(f"JSON datoteka kreiranata ({size_kb:.2f} KB)")
        return True
    else:
        print_error(f"JSON datoteka ne e kreiranata: {json_file}")
        return False

def validate_json(json_file):
    """Validirај JSON struktura"""
    try:
        with open(json_file, 'r', encoding='utf-8') as f:
            data = json.load(f)

        if not isinstance(data, dict):
            print_error("JSON mora da bide dict/object")
            return False

        symbol_count = len(data)
        total_predictions = sum(len(v) if isinstance(v, list) else 0 for v in data.values())

        print_success(f"JSON validen: {symbol_count} simboli, {total_predictions} predviduvanye")
        return True

    except json.JSONDecodeError as e:
        print_error(f"JSON greska: {e}")
        return False
    except Exception as e:
        print_error(f"Greska pri validacija: {e}")
        return False

def display_summary(symbols, successful_count):

    print_header("REZIME")

    print(f"Vkupno simboli: {len(symbols)}")
    print(f"Uspesni obrabotki: {Colors.GREEN}{successful_count}{Colors.ENDC}")
    print(f"Neuspesni obrabotki: {Colors.RED}{len(symbols) - successful_count}{Colors.ENDC}")

    success_rate = (successful_count / len(symbols) * 100) if symbols else 0
    print(f"Procent uspeh: {success_rate:.1f}%")

    if successful_count == len(symbols):
        print(f"\n{Colors.GREEN}{Colors.BOLD}[OK] SVE USPESHNO!{Colors.ENDC}")
    elif successful_count > 0:
        print(f"\n{Colors.YELLOW}{Colors.BOLD}[PARTIAL] DELUMNO USPESHNO{Colors.ENDC}")
    else:
        print(f"\n{Colors.RED}{Colors.BOLD}[ERROR] SVE NEUSPESHNI{Colors.ENDC}")

def main():
    print_header("LSTM BATCH PROCESSOR - FINAL CLEAN")
    print_info(f"Pocheток: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")

    csv_file = DEFAULT_CSV_FILE
    json_file = DEFAULT_OUTPUT_JSON

    # === CITAJ SIMBOLI ===
    symbols = read_csv_symbols(csv_file)
    if symbols is None:
        print_error("Ne mozham da zemetam simboli od CSV")
        sys.exit(1)

    if not symbols:
        print_error("Nema simboli za obrabotka!")
        sys.exit(1)

    # === PRIKAZI SIMBOLI ===
    print_header("SVE SIMBOLI ZA OBRABOTKA (BEZ FILTRIRANE)")
    if len(symbols) <= 30:
        for i, symbol in enumerate(symbols, 1):
            print(f"  {i}. {Colors.BOLD}{symbol}{Colors.ENDC}")
    else:
        for i, symbol in enumerate(symbols[:30], 1):
            print(f"  {i}. {Colors.BOLD}{symbol}{Colors.ENDC}")
        print(f"  ... i jos {len(symbols) - 30} simboli")

    # === PROVERKA PYTHON SKRIPTATA ===
    print_header("PROVERKI")
    if not check_python_script(PYTHON_SCRIPT):
        print_error("Ne mozham da processiram bez Python skriptata")
        sys.exit(1)

    # === POTVRDI ===
    print_header("POTVRDA")
    print(f"Gotov za obrabotka na {len(symbols)} SIMBOLI?")
    print(f"Vreme: ~{max(1, len(symbols) // 10)} minuti")
    print()
    response = input("Potvrdi [y/n]: ").strip().lower()
    if response not in ['y', 'yes']:
        print("Otkazi!")
        return

    # === OBRABOTI SIMBOLI ===
    print_header("OBRABOTKA")
    successful = 0
    failed_symbols = []

    for i, symbol in enumerate(symbols, 1):
        print(f"[{i}/{len(symbols)}] {Colors.BOLD}{symbol}{Colors.ENDC}...", end=" ")
        sys.stdout.flush()

        if run_lstm_for_symbol(symbol, csv_file):
            print(f"{Colors.GREEN}[OK]{Colors.ENDC}")
            successful += 1
        else:
            print(f"{Colors.RED}[FAIL]{Colors.ENDC}")
            failed_symbols.append(symbol)

        time.sleep(0.05)

    # === PROVERKA JSON ===
    print_header("VALIDACIJA JSON")
    if check_json_exists(json_file):
        if validate_json(json_file):
            print_success(f"JSON datoteka e gotova: {json_file}")
        else:
            print_error("JSON datoteka ima greska")

    # === REZIME ===
    display_summary(symbols, successful)

    if failed_symbols and len(failed_symbols) <= 20:
        print(f"\nNeuspesni simboli: {', '.join(failed_symbols)}")

    print_header("SLEDHNI CHEKORI")
    print_step("1. Startiraj Spring Boot:")
    print(f"   {Colors.BOLD}gradle bootRun{Colors.ENDC}")
    print()
    print_step("2. Proverka dali bazata e polna:")
    print(f"   {Colors.BOLD}curl http://localhost:8080/api/lstm/statistics{Colors.ENDC}")
    print()
    print_step("3. Zemi predviduvanye za simbol:")
    print(f"   {Colors.BOLD}curl http://localhost:8080/api/lstm/latest/BTC{Colors.ENDC}")

    print_header("GOTOVO!")
    print_info(f"Zavrsheno: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")

if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print(f"\n\n{Colors.YELLOW}Prekinuto od korisnik{Colors.ENDC}")
        sys.exit(0)
    except Exception as e:
        print_error(f"Fatalna greska: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)
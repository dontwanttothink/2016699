# /// script
# requires-python = ">=3.10"
# dependencies = [
#     "matplotlib",
#     "numpy",
#     "pandas",
#     "scipy",
# ]
# ///
from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
from matplotlib import font_manager
from scipy.optimize import curve_fit

BASE_DIR = Path(__file__).resolve().parent
FUENTE_DIR = BASE_DIR / 'fonts' / 'Figtree'

for ruta_fuente in FUENTE_DIR.glob('*.ttf'):
    font_manager.fontManager.addfont(str(ruta_fuente))
plt.rcParams['font.family'] = 'Figtree'

df = pd.read_csv(BASE_DIR / 'PlanificadorTiempos.csv')
n = df['Tamano'].to_numpy(dtype=float)

CLASES = {
    'n^2': lambda x: x ** 2,
    'n log n': lambda x: x * np.log(x),
}

# Clase esperada
PLANIFICADORES = {
    'ListPlan': ('ListPlan_mediana_ns', 'n^2'),
    'HashPlan': ('HashPlan_mediana_ns', 'n^2'),
    'HeapPlan': ('HeapPlan_mediana_ns', 'n^2'),
    'HashHeapPlan': ('HashHeapPlan_mediana_ns', 'n^2'),
    'HeapCredits': ('HeapCredits_mediana_ns', 'n log n'),
}


def ajustar(y, clase):
    f = CLASES[clase]
    modelo = lambda x, a, b: a * f(x) + b
    p0 = [y[-1] / f(n[-1]), 0.0]
    (a, b), _ = curve_fit(modelo, n, y, p0=p0)
    prediccion = modelo(n, a, b)
    ss_res = np.sum((np.log(y) - np.log(np.clip(prediccion, 1e-12, None))) ** 2)
    ss_tot = np.sum((np.log(y) - np.mean(np.log(y))) ** 2)
    r2_log = 1 - ss_res / ss_tot
    return a, b, r2_log


def exponente_potencia(y):
    mascara = n >= 500
    pendiente, _ = np.polyfit(np.log(n[mascara]), np.log(y[mascara]), 1)
    return pendiente


def graficar(nombre, columna, clase, a, b, r2_log, p):
    y = df[columna].to_numpy(dtype=float)
    x_fino = np.logspace(np.log10(n.min()), np.log10(n.max()), 200)
    f = CLASES[clase]

    plt.figure(figsize=(10, 6))
    plt.scatter(n, y, s=60, color='crimson', label=f'{nombre}: medianas medidas', zorder=3)
    plt.plot(x_fino, a * f(x_fino) + b, linestyle='--', color='dodgerblue',
             label=f'Ajuste: {a:.3g} · {clase} + {b:.3g}')
    plt.xscale('log')
    plt.yscale('log')
    plt.xlabel('Número de Materias (n)', fontsize=12)
    plt.ylabel('Tiempo Mediano (nanosegundos)', fontsize=12)
    plt.title(f'{nombre}: clase esperada {clase} (R² log = {r2_log:.4f}, pendiente log-log = {p:.2f})',
              fontsize=13, fontweight='bold')
    plt.grid(True, which='both', ls='--', alpha=0.5)
    plt.legend(fontsize=11)
    plt.savefig(BASE_DIR / f'ajuste_{nombre}.png', dpi=300, bbox_inches='tight')
    plt.close()


print(f"{'Planificador':<14}{'Clase':<10}{'a (ns)':>12}{'b (ns)':>14}{'R² log':>10}{'Pendiente n>=500':>18}")
for nombre, (columna, clase_esperada) in PLANIFICADORES.items():
    y = df[columna].to_numpy(dtype=float)
    p = exponente_potencia(y)
    for clase in CLASES:
        a, b, r2_log = ajustar(y, clase)
        marca = '  <- esperada' if clase == clase_esperada else ''
        print(f"{nombre:<14}{clase:<10}{a:>12.4g}{b:>14.4g}{r2_log:>10.4f}{p:>18.3f}{marca}")
        if clase == clase_esperada:
            graficar(nombre, columna, clase, a, b, r2_log, p)

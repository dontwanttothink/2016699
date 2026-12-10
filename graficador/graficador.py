# /// script
# requires-python = ">=3.10"
# dependencies = [
#     "matplotlib",
#     "pandas",
# ]
# ///

from pathlib import Path

import matplotlib.pyplot as plt
import pandas as pd
from matplotlib import font_manager

BASE_DIR = Path(__file__).resolve().parent
FUENTE_DIR = BASE_DIR / 'fonts' / 'Figtree'

for ruta_fuente in FUENTE_DIR.glob('*.ttf'):
    font_manager.fontManager.addfont(str(ruta_fuente))
plt.rcParams['font.family'] = 'Figtree'

df = pd.read_csv(BASE_DIR / 'PlanificadorTiempos.csv')

print("Datos del CSV:")
print(df)

plt.figure(figsize=(10, 6))

plt.plot(df['Tamano'], df['ListPlan_mediana_ns'], marker='o', linestyle='-', label='ListPlan (mediana, ns)', color='crimson')
plt.plot(df['Tamano'], df['HeapPlan_mediana_ns'], marker='s', linestyle='--', label='HeapPlan (mediana, ns)', color='dodgerblue')
plt.plot(df['Tamano'], df['HashHeapPlan_mediana_ns'], marker='^', linestyle='-.', label='HashHeapPlan (mediana, ns)', color='seagreen')
plt.plot(df['Tamano'], df['HashPlan_mediana_ns'], marker='D', linestyle=':', label='HashPlan (mediana, ns)', color='darkorange')
plt.plot(df['Tamano'], df['HeapCredits_mediana_ns'], marker='v', linestyle='-', label='HeapCredits (mediana, ns)', color='purple')

plt.xlabel('Número de Materias (n)', fontsize=12)
plt.ylabel('Tiempo Mediano (nanosegundos)', fontsize=12)
plt.title('Comparación de Rendimiento de Planificadores', fontsize=14, fontweight='bold')
plt.legend(fontsize=11)
plt.grid(True, which="both", ls="--", alpha=0.5)

plt.yscale('log')

plt.savefig(BASE_DIR / 'rendimiento_tiempos.png', dpi=300, bbox_inches='tight')
plt.show()

plt.figure(figsize=(10, 4))
plt.plot(df['Tamano'], df['ListPlanSemestres'], marker='o', label='Semestres ListPlan', color='crimson')
plt.plot(df['Tamano'], df['HeapPlanSemestres'], marker='^', linestyle='--',label='Semestres HeapPlan', color='dodgerblue', alpha=0.8)
plt.plot(df['Tamano'], df['HashHeapPlanSemestres'], marker='^', linestyle='-.', label='Semestres HashHeapPlan', color='seagreen', alpha=0.8)
plt.plot(df['Tamano'], df['HashPlanSemestres'], marker='D', linestyle=':', label='Semestres HashPlan', color='darkorange', alpha=0.8)
plt.plot(df['Tamano'], df['HeapCreditsSemestres'], marker='v', linestyle='-', label='Semestres HeapCredits', color='purple', alpha=0.8)
plt.xlabel('Número de Materias (n)')
plt.ylabel('Cantidad de Semestres')
plt.title('Comparación de Semestres Requeridos')
plt.legend()
plt.grid(True)
plt.savefig(BASE_DIR / 'rendimiento_semestres.png', dpi=300, bbox_inches='tight')
plt.show()

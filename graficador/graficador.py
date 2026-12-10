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

plt.xlabel('Numero de Materias (n)', fontsize=12)
plt.ylabel('Tiempo Mediano (nanosegundos)', fontsize=12)
plt.title('Comparacion de Rendimiento: ListPlan vs HeapPlan', fontsize=14, fontweight='bold')
plt.legend(fontsize=11)
plt.grid(True, which="both", ls="--", alpha=0.5)

plt.yscale('log')

plt.savefig(BASE_DIR / 'rendimiento_tiempos.png', dpi=300, bbox_inches='tight')
plt.show()

plt.figure(figsize=(10, 4))
plt.plot(df['Tamano'], df['ListPlanSemestres'], marker='o', label='Semestres ListPlan', color='crimson')
plt.plot(df['Tamano'], df['HeapPlanSemestres'], marker='^', linestyle='--',label='Semestres HeapPlan', color='dodgerblue', alpha=0.8)
plt.xlabel('Numero de Materias (n)')
plt.ylabel('Cantidad de Semestres')
plt.title('Comparacion de Semestres Requeridos')
plt.legend()
plt.grid(True)
plt.savefig(BASE_DIR / 'rendimiento_semestres.png', dpi=300, bbox_inches='tight')
plt.show()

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

ESTILOS = {
    'ListPlan': ('ListPlan_mediana_ns', 'o', '-', 'crimson'),
    'HeapPlan': ('HeapPlan_mediana_ns', 's', '--', 'dodgerblue'),
    'HashHeapPlan': ('HashHeapPlan_mediana_ns', '^', '-.', 'seagreen'),
    'HashPlan': ('HashPlan_mediana_ns', 'D', ':', 'darkorange'),
    'HeapCredits': ('HeapCredits_mediana_ns', 'v', '-', 'purple'),
}


def graficar_tiempos(escala, archivo, titulo, planificadores):
    plt.figure(figsize=(10, 6))

    for nombre in planificadores:
        columna, marcador, estilo, color = ESTILOS[nombre]
        plt.plot(df['Tamano'], df[columna], marker=marcador, linestyle=estilo,
                 label=f'{nombre} (mediana, ns)', color=color)

    plt.xlabel('Número de Materias (n)', fontsize=12)
    plt.ylabel('Tiempo Mediano (nanosegundos)', fontsize=12)
    plt.title(titulo, fontsize=14, fontweight='bold')
    plt.legend(fontsize=11)
    plt.grid(True, which="both", ls="--", alpha=0.5)

    plt.yscale(escala)

    plt.savefig(BASE_DIR / archivo, dpi=300, bbox_inches='tight')
    plt.show()


graficar_tiempos('log', 'rendimiento_tiempos.png', 'Comparación de Rendimiento de Planificadores',
                 list(ESTILOS))
graficar_tiempos('linear', 'rendimiento_tiempos_lineal.png',
                 'Comparación de Rendimiento (escala lineal, ListPlan y HeapCredits)',
                 ['ListPlan', 'HeapCredits'])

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

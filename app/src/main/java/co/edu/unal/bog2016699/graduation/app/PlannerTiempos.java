package co.edu.unal.bog2016699.graduation.app;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import co.edu.unal.bog2016699.graduation.algorithm.Planner;
import co.edu.unal.bog2016699.graduation.structures.Course;
import co.edu.unal.bog2016699.graduation.structures.HashCourse;
import co.edu.unal.bog2016699.graduation.structures.DynamicArray;
import co.edu.unal.bog2016699.graduation.structures.HeapPlan;
import co.edu.unal.bog2016699.graduation.structures.ListPlan;
import co.edu.unal.bog2016699.graduation.structures.HashHeapPlan;
import co.edu.unal.bog2016699.graduation.structures.HashPlan;

public class PlannerTiempos {
	public static void main(String[] args) throws IOException {
		final int[] TAMAÑOS = { 10, 50, 100, 500, 1_000, 5_000, 7_000 };
		final int WARMUP_ITERATIONS = 5;
		final int INTENTOS = 20;
		final int CREDITOS_MAX = 20;

		Random rand = new Random(42);

		Map<Integer, Map<String, Double>> resultados = new LinkedHashMap<>();

		for (int n : TAMAÑOS) {
			System.out.printf("n = %d materias\n", n);

			for (int w = 0; w < WARMUP_ITERATIONS; w++) {
				long seed = rand.nextLong();
				ListPlan planListWarmup = construirListPlan(generarMaterias(n, new Random(seed)));
				Planner.plan(planListWarmup, n, CREDITOS_MAX);
				HeapPlan planHeapWarmup = construirHeapPlan(generarMaterias(n, new Random(seed)));
				Planner.plan(planHeapWarmup, CREDITOS_MAX);
				HashHeapPlan planHashHeapPlanWarmup = construirHashHeapPlan(generarHashMaterias(n, new Random(seed)));
				Planner.plan(planHashHeapPlanWarmup, CREDITOS_MAX);
				DynamicArray<HashCourse> materiasHashPlan = generarHashMaterias(n, new Random(seed));
				HashPlan planHashWarmup = construirHashPlan(materiasHashPlan);
				Planner.planHash(planHashWarmup, materiasHashPlan.size(), CREDITOS_MAX);
				Planner.planByCredits(generarMaterias(n, new Random(seed)), CREDITOS_MAX, false);
			}

			long[] tiemposList = new long[INTENTOS];
			long[] tiemposHeap = new long[INTENTOS];
			long[] tiemposHashHeapPlan = new long[INTENTOS];
			long[] tiemposHashPlan = new long[INTENTOS];
			long[] tiemposHeapCredits = new long[INTENTOS];
			int semestresPromedioList = 0;
			int semestresPromedioHeap = 0;
			int semestresPromedioHashHeapPlan = 0;
			int semestresPromedioHashPlan = 0;
			int semestresPromedioHeapCredits = 0;

			for (int rep = 0; rep < INTENTOS; rep++) {
				// Es necesario generar las materias varias veces porque los métodos de
				// planificación destruyen las estructuras :p

				long seed = rand.nextLong();

				// ----- ListPlan -----
				ListPlan listPlan = construirListPlan(generarMaterias(n, new Random(seed)));
				System.gc();

				long inicio = System.nanoTime();
				semestresPromedioList += Planner.plan(listPlan, n, CREDITOS_MAX).size();
				long fin = System.nanoTime();
				tiemposList[rep] = fin - inicio;

				// ----- HeapPlan -----
				HeapPlan heapPlan = construirHeapPlan(generarMaterias(n, new Random(seed)));
				System.gc();

				inicio = System.nanoTime();
				semestresPromedioHeap += Planner.plan(heapPlan, CREDITOS_MAX).size();
				fin = System.nanoTime();
				tiemposHeap[rep] = fin - inicio;

				// ----- HashHeapPlan -----
				HashHeapPlan HashHeapPlan = construirHashHeapPlan(generarHashMaterias(n, new Random(seed)));
				System.gc();

				inicio = System.nanoTime();
				semestresPromedioHashHeapPlan += Planner.plan(HashHeapPlan, CREDITOS_MAX).size();
				fin = System.nanoTime();
				tiemposHashHeapPlan[rep] = fin - inicio;

				// ----- HashPlan -----
				DynamicArray<HashCourse> materiasHashPlan = generarHashMaterias(n, new Random(seed));
				HashPlan HashPlan = construirHashPlan(materiasHashPlan);
				System.gc();

				inicio = System.nanoTime();
				semestresPromedioHashPlan += Planner.planHash(HashPlan, materiasHashPlan.size(), CREDITOS_MAX).size();
				fin = System.nanoTime();
				tiemposHashPlan[rep] = fin - inicio;

				// ----- HeapCredits -----
				Course[] materiasHeapCredits = generarMaterias(n, new Random(seed));
				System.gc();

				inicio = System.nanoTime();
				semestresPromedioHeapCredits += Planner.planByCredits(materiasHeapCredits, CREDITOS_MAX, false).size();
				fin = System.nanoTime();
				tiemposHeapCredits[rep] = fin - inicio;
			}

			Map<String, Double> promedios = new LinkedHashMap<>();
			promedios.put("ListPlan", mediana(tiemposList));
			promedios.put("HeapPlan", mediana(tiemposHeap));
			promedios.put("HashHeapPlan", mediana(tiemposHashHeapPlan));
			promedios.put("HashPlan", mediana(tiemposHashPlan));
			promedios.put("HeapCredits", mediana(tiemposHeapCredits));
			promedios.put("ListPlanSemestres", semestresPromedioList / (double) INTENTOS);
			promedios.put("HeapPlanSemestres", semestresPromedioHeap / (double) INTENTOS);
			promedios.put("HashHeapPlanSemestres", semestresPromedioHashHeapPlan / (double) INTENTOS);
			promedios.put("HashPlanSemestres", semestresPromedioHashPlan / (double) INTENTOS);
			promedios.put("HeapCreditsSemestres", semestresPromedioHeapCredits / (double) INTENTOS);
			resultados.put(n, promedios);
		}

		guardarCSV("graficador/PlanificadorTiempos.csv", resultados);
	}

	private static double mediana(long[] valores) {
		long[] copia = valores.clone();
		Arrays.sort(copia);
		int m = copia.length / 2;
		return copia.length % 2 == 1 ? copia[m] : (copia[m - 1] + copia[m]) / 2.0;
	}

	private static Course[] generarMaterias(int n, Random rand) {
		Course[] materias = new Course[n];
		for (int i = 0; i < n; i++) {
			int creditos = 2 + rand.nextInt(4);
			materias[i] = new Course(i, "" + i, creditos);
		}

		for (int i = 0; i < n; i++) {
			Course actual = materias[i];
			int numPrerrequisitos = rand.nextInt(3);

			for (int j = 0; j < numPrerrequisitos; j++) {
				if (i > 0) {
					int idxPadre = rand.nextInt(i);
					Course padre = materias[idxPadre];
					if (!actual.getPrerequisites().contains(padre)) {
						actual.getPrerequisites().add(padre);
						padre.getDependents().add(actual);
					}
				}
			}
		}
		return materias;
	}

	private static DynamicArray<HashCourse> generarHashMaterias(int n, Random rand) {
		DynamicArray<HashCourse> materias = new DynamicArray<>();
		for (int i = 0; i < n; i++) {
			int creditos = 2 + rand.nextInt(4);
			materias.add(new HashCourse(i, "" + i, creditos));
		}

		for (int i = 0; i < n; i++) {
			HashCourse actual = materias.get(i);
			int numPrerrequisitos = rand.nextInt(3);

			for (int j = 0; j < numPrerrequisitos; j++) {
				if (i > 0) {
					int idxPadre = rand.nextInt(i);
					HashCourse padre = materias.get(idxPadre);
					if (!actual.getPrerequisites().exists(padre)) {
						actual.getPrerequisites().insert(padre);
						padre.getDependents().insert(actual);
					}
				}
			}
		}
		return materias;
	}

	private static ListPlan construirListPlan(Course[] materias) {
		ListPlan plan = new ListPlan();
		for (Course materia : materias) {
			if (materia.isAvailable()) {
				plan.agregarRaiz(materia);
			}
		}
		return plan;
	}

	private static HeapPlan construirHeapPlan(Course[] materias) {
		HeapPlan plan = new HeapPlan();
		for (Course materia : materias) {
			plan.put(materia);
		}
		return plan;
	}

	private static HashHeapPlan construirHashHeapPlan(DynamicArray<HashCourse> materias) {
		HashHeapPlan plan = new HashHeapPlan();
		for (HashCourse materia : materias) {
			plan.put(materia);
		}
		return plan;
	}

	private static HashPlan construirHashPlan(DynamicArray<HashCourse> materias) {
		HashPlan plan = new HashPlan();
		for (HashCourse materia : materias) {
			if (materia.isAvailable()) {
				plan.agregarRaiz(materia);
			}
		}
		return plan;
	}

	private static void guardarCSV(String ruta, Map<Integer, Map<String, Double>> resultados) throws IOException {
		try (PrintWriter csv = new PrintWriter(new FileWriter(ruta))) {
			csv.println(
					"Tamano,ListPlan_mediana_ns,HeapPlan_mediana_ns,HashHeapPlan_mediana_ns,HashPlan_mediana_ns,HeapCredits_mediana_ns,ListPlanSemestres,HeapPlanSemestres,HashHeapPlanSemestres,HashPlanSemestres,HeapCreditsSemestres");
			for (var fila : resultados.entrySet()) {
				int n = fila.getKey();
				double tList = fila.getValue().get("ListPlan");
				double tHeap = fila.getValue().get("HeapPlan");
				double tHashHeapPlan = fila.getValue().get("HashHeapPlan");
				double tHashPlan = fila.getValue().get("HashPlan");
				double tHeapCredits = fila.getValue().get("HeapCredits");
				double semestresList = fila.getValue().get("ListPlanSemestres");
				double semestresHeap = fila.getValue().get("HeapPlanSemestres");
				double semestresHashHeapPlan = fila.getValue().get("HashHeapPlanSemestres");
				double semestresHashPlan = fila.getValue().get("HashPlanSemestres");
				double semestresHeapCredits = fila.getValue().get("HeapCreditsSemestres");

				csv.println(String.format(Locale.US, "%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f", n, tList,
						tHeap, tHashHeapPlan, tHashPlan, tHeapCredits,
						semestresList, semestresHeap, semestresHashHeapPlan, semestresHashPlan, semestresHeapCredits));
			}
		}
	}
}

package co.edu.unal.bog2016699.graduation.algorithm;

import co.edu.unal.bog2016699.graduation.structures.DynamicArray;
import co.edu.unal.bog2016699.graduation.structures.HashCourse;
import co.edu.unal.bog2016699.graduation.structures.HashHeapPlan;
import co.edu.unal.bog2016699.graduation.structures.HashPlan;
import co.edu.unal.bog2016699.graduation.structures.HeapPlan;
import co.edu.unal.bog2016699.graduation.structures.ListPlan;
import co.edu.unal.bog2016699.graduation.structures.Course;

public class Planner {
	public static DynamicArray<DynamicArray<Course>> plan(ListPlan plan, int totalMaterias, int maxCredits) {
		DynamicArray<DynamicArray<Course>> semestres = new DynamicArray<>();
		int materiasPlanificadas = 0;

		while (plan.getRoots().size() > 0) {
			DynamicArray<Course> semestreActual = new DynamicArray<>();
			int creditosUsados = 0;

			DynamicArray<Course> materiasCandidatas = new DynamicArray<Course>(plan.getRoots());
			while (materiasCandidatas.size() > 0) {
				Course mejorMateria = null;
				for (Course materia : materiasCandidatas) {
					if (creditosUsados + materia.getCredits() <= maxCredits) {
						if (mejorMateria == null || materia.comparePriority(mejorMateria) > 0) {
							mejorMateria = materia;
						}
					}
				}

				if (mejorMateria == null)
					break;
				else {
					semestreActual.add(mejorMateria);
					creditosUsados += mejorMateria.getCredits();

					materiasCandidatas.remove(mejorMateria);
				}
			}

			if (semestreActual.size() == 0)
				throw new ImpossiblePlanException("Existen materias con más creditos que " + maxCredits);

			for (Course materia : semestreActual) {
				plan.eliminar(materia);
			}
			materiasPlanificadas += semestreActual.size();
			semestres.add(semestreActual);
		}

		if (materiasPlanificadas != totalMaterias) {
			throw new ImpossiblePlanException("Es imposible completar este plan de estudios.");
		}
		return semestres;
	}

	public static DynamicArray<DynamicArray<Course>> plan(HeapPlan plan, int maxCredits) {
		DynamicArray<DynamicArray<Course>> semestres = new DynamicArray<>();
		while (plan.size() > 0) {
			DynamicArray<Course> semestreActual = new DynamicArray<>();
			int creditosUsados = 0;

			while (true) {
				Course materia = plan.extractMaxAvailableGivenMaximumCredits(maxCredits - creditosUsados);
				if (materia == null)
					break;

				semestreActual.add(materia);
				creditosUsados += materia.getCredits();
			}

			if (semestreActual.size() == 0) {
				throw new ImpossiblePlanException("Es imposible completar este plan de estudios.");
			}

			for (Course materia : semestreActual) {
				for (Course dependiente : materia.getDependents()) {
					dependiente.removePrerequisite(materia);
					plan.notifyPriorityChanged(dependiente);
				}
			}

			semestres.add(semestreActual);
		}
		return semestres;
	}

	public static DynamicArray<DynamicArray<HashCourse>> plan(HashHeapPlan plan, int maxCredits) {
		DynamicArray<DynamicArray<HashCourse>> semestres = new DynamicArray<>();
		while (plan.size() > 0) {
			DynamicArray<HashCourse> semestreActual = new DynamicArray<>();
			int creditosUsados = 0;

			while (true) {
				HashCourse materia = plan.extractMaxAvailableGivenMaximumCredits(maxCredits - creditosUsados);
				if (materia == null)
					break;

				semestreActual.add(materia);
				creditosUsados += materia.getCredits();
			}

			if (semestreActual.size() == 0) {
				throw new ImpossiblePlanException("Es imposible completar este plan de estudios.");
			}

			for (HashCourse materia : semestreActual) {
				for (HashCourse dependiente : materia.getDependents()) {
					dependiente.removePrerequisite(materia);
					plan.notifyPriorityChanged(dependiente);
				}
			}

			semestres.add(semestreActual);
		}
		return semestres;
	}

	public static DynamicArray<DynamicArray<HashCourse>> planHash(HashPlan plan, int totalMaterias, int maxCredits) {
		DynamicArray<DynamicArray<HashCourse>> semestres = new DynamicArray<>();
		int materiasPlanificadas = 0;

		while (plan.getRoots().size() > 0) {
			DynamicArray<HashCourse> semestreActual = new DynamicArray<>();
			int creditosUsados = 0;

			DynamicArray<HashCourse> materiasCandidatas = new DynamicArray<HashCourse>(plan.getRoots());
			while (materiasCandidatas.size() > 0) {
				HashCourse mejorMateria = null;
				for (HashCourse materia : materiasCandidatas) {
					if (creditosUsados + materia.getCredits() <= maxCredits) {
						if (mejorMateria == null || materia.comparePriority(mejorMateria) > 0) {
							mejorMateria = materia;
						}
					}
				}

				if (mejorMateria == null)
					break;
				else {
					semestreActual.add(mejorMateria);
					creditosUsados += mejorMateria.getCredits();

					materiasCandidatas.remove(mejorMateria);
				}
			}

			if (semestreActual.size() == 0)
				throw new ImpossiblePlanException("Existen materias con más creditos que " + maxCredits);

			for (HashCourse materia : semestreActual) {
				plan.eliminar(materia);
			}
			materiasPlanificadas += semestreActual.size();
			semestres.add(semestreActual);
		}

		if (materiasPlanificadas != totalMaterias) {
			throw new ImpossiblePlanException("Es imposible completar este plan de estudios.");
		}
		return semestres;
	}

	public static DynamicArray<DynamicArray<HashCourse>> planHashCandidateHeap(HashPlan plan, int totalMaterias,
			int maxCredits, boolean verbose) {
		DynamicArray<DynamicArray<HashCourse>> semestres = new DynamicArray<>();
		int materiasPlanificadas = 0;

		while (plan.getRoots().size() > 0) {
			DynamicArray<HashCourse> semestreActual = new DynamicArray<>();
			int creditosUsados = 0;

			HashHeapPlan candidatas = new HashHeapPlan(verbose);
			for (HashCourse raiz : plan.getRoots()) {
				candidatas.put(raiz);
			}
			while (candidatas.size() > 0 && creditosUsados < maxCredits) {
				HashCourse materia = candidatas.extractMax();
				if (creditosUsados + materia.getCredits() <= maxCredits) {
					semestreActual.add(materia);
					creditosUsados += materia.getCredits();
				}
			}

			if (semestreActual.size() == 0)
				throw new ImpossiblePlanException("Existen materias con más creditos que " + maxCredits);

			for (HashCourse materia : semestreActual) {
				plan.eliminar(materia);
			}
			materiasPlanificadas += semestreActual.size();
			semestres.add(semestreActual);
		}

		if (materiasPlanificadas != totalMaterias) {
			throw new ImpossiblePlanException("Es imposible completar este plan de estudios.");
		}
		return semestres;
	}
}

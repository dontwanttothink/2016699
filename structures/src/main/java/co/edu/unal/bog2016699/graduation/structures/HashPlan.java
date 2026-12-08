package co.edu.unal.bog2016699.graduation.structures;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class HashPlan {
	private final HashSet<HashCourse> roots;
	private final boolean verbose;

	public HashPlan() {
		this(false);
	}

	public HashPlan(boolean verbose) {
		this.verbose = verbose;
		this.roots = new HashSet<>(course -> course.id, verbose);
	}

	public List<HashCourse> getRoots() {
		List<HashCourse> out = new ArrayList<>(roots.size());
		for (HashCourse root : roots) {
			out.add(root);
		}
		return out;
	}

	public void agregarRaiz(HashCourse materia) {
		roots.insert(materia);
		lookingGlass();
	}

	public void eliminar(HashCourse materia) {
		if (roots.exists(materia)) {
			for (HashCourse dependiente : materia.dependents) {
				dependiente.prerequisites.delete(materia);
				if (dependiente.prerequisites.size() == 0) {
					roots.insert(dependiente);
				}
			}

			roots.delete(materia);
		} else {
			for (HashCourse padre : materia.prerequisites) {
				for (HashCourse dependiente : materia.dependents) {
					padre.dependents.insert(dependiente);
					dependiente.prerequisites.insert(padre);

					dependiente.prerequisites.delete(materia);

					if (dependiente.prerequisites.size() == 0) {
						roots.insert(dependiente);
					}
				}
				padre.dependents.delete(materia);
			}
		}
		lookingGlass();
	}

	private static void collectEdges(HashCourse course, HashSet<HashCourse> visited, List<String> edges) {
		if (visited.exists(course)) {
			return;
		}
		visited.insert(course);
		for (HashCourse dependiente : course.dependents) {
			edges.add(String.valueOf(course.id));
			edges.add(String.valueOf(dependiente.id));
			collectEdges(dependiente, visited, edges);
		}
	}

	@Override
	public String toString() {
		List<String> edges = new ArrayList<>();
		HashSet<HashCourse> visited = new HashSet<>(course -> course.id);
		for (HashCourse root : roots) {
			collectEdges(root, visited, edges);
		}
		List<Integer> nodes = new ArrayList<>();
		for (HashCourse course : visited) {
			nodes.add(course.id);
		}
		Collections.sort(nodes);
		return edges.stream().collect(Collectors.joining(" ")) + "\n"
				+ nodes.stream().map(String::valueOf).collect(Collectors.joining(" "));
	}

	private void lookingGlass() {
		if (!verbose) {
			return;
		}

		IO.println("Estado del plan (hash):\n" + this);
	}
}

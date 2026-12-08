package co.edu.unal.bog2016699.graduation.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

import co.edu.unal.bog2016699.graduation.algorithm.ImpossiblePlanException;
import co.edu.unal.bog2016699.graduation.algorithm.Planner;
import co.edu.unal.bog2016699.graduation.structures.*;

public class App {
	private static final int DEFAULT_MAX_CREDITS = 20;

	private static final String USAGE = """
			Usage: planner --algorithm <id> [--max-credits <n>] [--verbose]

			Arguments:
			    file        Input file, or - to read from standard input.

			Options:
			    --algorithm <id>      Set to 0 for the list-based planner.
			                          Set to 1 for the heap-based planner.
			                          Set to 2 for the hash-heap planner.
			                          Set to 3 for the hash-based planner.
			                          Set to 4 for the hash-based planner with a heap of candidates.
			    --max-credits <n>     Maximum number of credits per semester. Defaults to 20.
				--verbose    Output the state of internal data structures.
			""";

	public static void main(String[] args) throws IOException {
		if (args.length == 1 && args[0].equals("--help")) {
			usage();
			return;
		}

		String algorithm = null, file = null;
		boolean valid = true, verbose = false;
		int maxCredits = DEFAULT_MAX_CREDITS;

		for (int i = 0; i < args.length; i++) {
			switch (args[i]) {
				case "--algorithm" -> algorithm = (++i < args.length) ? args[i] : null;
				case "--max-credits" -> {
					try {
						maxCredits = Integer.parseInt((++i < args.length) ? args[i] : "");
					} catch (NumberFormatException e) {
						valid = false;
					}
				}
				case "--verbose" -> verbose = true;
				default -> {
					if (file == null)
						file = args[i];
					else
						valid = false;
				}
			}
		}

		if (algorithm == null || file == null || maxCredits < 1) {
			valid = false;
		}

		boolean algorithmOk = algorithm != null && algorithm.matches("[0-4]");

		if (valid && algorithmOk) {
			String input = file.equals("-") ? new String(System.in.readAllBytes()) : Files.readString(Path.of(file));
			try {
				switch (algorithm) {
					case "0" -> listPlanner(input, verbose, maxCredits);
					case "1" -> heapPlanner(input, verbose, maxCredits);
					case "2" -> hashHeapPlanner(input, verbose, maxCredits);
					case "3" -> hashPlanner(input, verbose, maxCredits);
					case "4" -> hashCandidateHeapPlanner(input, verbose, maxCredits);
				}
			} catch (ImpossiblePlanException e) {
				System.err.println(e.getMessage());
				System.exit(2);
			}
			return;
		}

		usage();
		System.exit(1);
	}

	static String semesterToString(DynamicArray<Course> semester) {
		return semester.stream().map(c -> String.valueOf(c.getId())).collect(Collectors.joining(" "));
	}

	static String hashSemesterToString(DynamicArray<HashCourse> semester) {
		return semester.stream().map(c -> String.valueOf(c.getId())).collect(Collectors.joining(" "));
	}

	static void printSemesters(DynamicArray<DynamicArray<Course>> semesters) {
		System.out.println(semesters.stream().map(App::semesterToString).collect(Collectors.joining("|")));
	}

	static void printHashSemesters(DynamicArray<DynamicArray<HashCourse>> semesters) {
		System.out.println(semesters.stream().map(App::hashSemesterToString).collect(Collectors.joining("|")));
	}

	static void listPlanner(String input, boolean verbose, int maxCredits) {
		Course[] courses = Course.from(input);
		ListPlan plan = new ListPlan(verbose);
		for (Course course : courses) {
			if (course.isAvailable()) {
				plan.agregarRaiz(course);
			}
		}
		printSemesters(Planner.plan(plan, courses.length, maxCredits));
	}

	static void heapPlanner(String input, boolean verbose, int maxCredits) {
		Course[] courses = Course.from(input);
		HeapPlan plan = new HeapPlan(verbose);

		for (Course course : courses) {
			plan.put(course);
		}
		printSemesters(Planner.plan(plan, maxCredits));
	}

	static void hashHeapPlanner(String input, boolean verbose, int maxCredits) {
		HashCourse[] courses = HashCourse.from(input);
		HashHeapPlan plan = new HashHeapPlan(verbose);

		for (HashCourse course : courses) {
			plan.put(course);
		}
		printHashSemesters(Planner.plan(plan, maxCredits));
	}

	static void hashPlanner(String input, boolean verbose, int maxCredits) {
		HashCourse[] courses = HashCourse.from(input);
		HashPlan plan = new HashPlan(verbose);
		for (HashCourse course : courses) {
			if (course.isAvailable()) {
				plan.agregarRaiz(course);
			}
		}
		printHashSemesters(Planner.planHash(plan, courses.length, maxCredits));
	}

	static void hashCandidateHeapPlanner(String input, boolean verbose, int maxCredits) {
		HashCourse[] courses = HashCourse.from(input);
		HashPlan plan = new HashPlan(verbose);
		for (HashCourse course : courses) {
			if (course.isAvailable()) {
				plan.agregarRaiz(course);
			}
		}
		printHashSemesters(Planner.planHashCandidateHeap(plan, courses.length, maxCredits, verbose));
	}

	private static void usage() {
		System.out.println(USAGE);
	}
}

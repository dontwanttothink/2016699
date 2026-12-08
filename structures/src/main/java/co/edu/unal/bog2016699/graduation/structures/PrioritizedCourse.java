package co.edu.unal.bog2016699.graduation.structures;

public interface PrioritizedCourse<C> {
	int getId();

	int getCredits();

	boolean isAvailable();

	int comparePriority(C other);
}

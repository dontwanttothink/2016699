package co.edu.unal.bog2016699.graduation.structures;

public class HashCourse {
	final int id;
	final int credits;
	final String nombre;
	final HashSet<HashCourse> dependents = new HashSet<>(course -> course.id);
	final HashSet<HashCourse> prerequisites = new HashSet<>(course -> course.id);

	public HashCourse(int id, String nombre, int creditos) {
		this.id = id;
		this.nombre = nombre;
		this.credits = creditos;
	}

	public void addDependent(HashCourse materia) {
		this.dependents.insert(materia);
		materia.prerequisites.insert(this);
	}

	public void removePrerequisite(HashCourse materia) {
		this.prerequisites.delete(materia);
	}

	public String getName() {
		return nombre;
	}

	public int getId() {
		return id;
	}

	public int getCredits() {
		return credits;
	}

	public HashSet<HashCourse> getDependents() {
		return dependents;
	}

	public HashSet<HashCourse> getPrerequisites() {
		return prerequisites;
	}

	public int getDependentsCount() {
		return dependents.size();
	}

	public boolean isAvailable() {
		return prerequisites.size() == 0;
	}

	public int comparePriority(HashCourse materia) {
		if (this.isAvailable() != materia.isAvailable()) {
			return this.isAvailable() ? 1 : -1;
		}
		return dependents.size() - materia.dependents.size();
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof HashCourse other && other.id == id;
	}

	@Override
	public int hashCode() {
		return Integer.hashCode(id);
	}
}

package co.edu.unal.bog2016699.graduation.structures;

/**
 * Idéntico a {@link HeapPlan}, pero usando un {@link HashMap} en vez de un
 * {@link AVLTree} para mantenerse al tanto de los índices de un curso dado.
 */
public class HashHeapPlan extends CourseHeap<HashCourse> {
	private static final class CourseIndexRecord {
		HashCourse course;
		int index;

		CourseIndexRecord(HashCourse course, int index) {
			this.course = course;
			this.index = index;
		}

		@Override
		public String toString() {
			return course.id + "," + index;
		}
	}

	private final HashMap<CourseIndexRecord> indices;

	public HashHeapPlan() {
		this(false);
	}

	public HashHeapPlan(boolean verbose) {
		super(verbose);
		this.indices = new HashMap<CourseIndexRecord>(verbose);
	}

	@Override
	protected String label() {
		return "Estado del Heap (hash):";
	}

	@Override
	protected void moved(HashCourse course, int index) {
		CourseIndexRecord record = indices.maybeGet(course.id);
		if (record == null) {
			indices.insert(course.id, new CourseIndexRecord(course, index));
		} else {
			record.index = index;
		}
	}

	@Override
	public void put(HashCourse materia) {
		if (indices.exists(materia.id)) {
			throw new IllegalArgumentException("course " + materia.id + " is already in the heap");
		}
		super.put(materia);
	}

	@Override
	public HashCourse extractMax() {
		HashCourse max = super.extractMax();
		indices.delete(max.id);
		return max;
	}

	public void notifyPriorityChanged(HashCourse materia) {
		CourseIndexRecord record = indices.maybeGet(materia.id);
		if (record == null) {
			return;
		}
		siftUp(record.index);
		siftDown(record.index);
		lookingGlass();
	}
}

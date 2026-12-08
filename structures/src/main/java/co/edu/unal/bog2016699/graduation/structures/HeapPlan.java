package co.edu.unal.bog2016699.graduation.structures;

public class HeapPlan extends CourseHeap<Course> {
	private static final class CourseIndexRecord {
		Course course;
		int index;

		CourseIndexRecord(Course course, int index) {
			this.course = course;
			this.index = index;
		}

		@Override
		public String toString() {
			return course.id + "," + index;
		}
	}

	private final AVLTree<CourseIndexRecord> indices;

	public HeapPlan() {
		this(false);
	}

	public HeapPlan(boolean verbose) {
		this(verbose, -1);
	}

	public HeapPlan(boolean verbose, int id) {
		super(verbose, id);
		this.indices = new AVLTree<CourseIndexRecord>(record -> record.course.id, verbose);
	}

	@Override
	protected void moved(Course course, int index) {
		indices.maybeFind(course.id).ifPresentOrElse(record -> record.index = index,
				() -> indices.put(new CourseIndexRecord(course, index)));
	}

	@Override
	public void put(Course materia) {
		if (indices.has(materia.id)) {
			throw new IllegalArgumentException("course " + materia.id + " is already in the heap");
		}
		super.put(materia);
	}

	@Override
	public Course extractMax() {
		Course max = super.extractMax();
		indices.delete(max.id);
		return max;
	}

	public void notifyPriorityChanged(Course materia) {
		if (!indices.has(materia.id)) {
			return;
		}
		int i = indices.find(materia.id).index;
		siftUp(i);
		siftDown(i);
		lookingGlass();
	}
}

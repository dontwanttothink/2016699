package co.edu.unal.bog2016699.graduation.structures;

import java.util.NoSuchElementException;

/**
 * Idéntico a {@link HeapPlan}, pero usando un {@link HashMap} en vez de un
 * {@link AVLTree} para mantenerse al tanto de los índices de un curso dado.
 */
public class HashHeapPlan {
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
	private final boolean verbose;
	private DynamicArray<HashCourse> heap;
	private int size;

	public HashHeapPlan() {
		this(false);
	}

	public HashHeapPlan(boolean verbose) {
		this.verbose = verbose;
		indices = new HashMap<CourseIndexRecord>(verbose);
		heap = new DynamicArray<>();
		size = 0;
	}

	private int parent(int i) {
		return (i - 1) / 2;
	}

	private int leftChild(int i) {
		return 2 * i + 1;
	}

	private int rightChild(int i) {
		return 2 * i + 2;
	}

	private void swap(int i, int j) {
		HashCourse temp = heap.get(i);
		heap.set(i, heap.get(j));
		indices.get(heap.get(j).id).index = i;
		heap.set(j, temp);
		indices.get(temp.id).index = j;
	}

	private void siftUp(int i) {
		if (i == 0 || heap.get(i).comparePriority(heap.get(parent(i))) <= 0)
			return;
		swap(i, parent(i));
		siftUp(parent(i));
	}

	private void siftDown(int i) {
		int max = i;

		if (leftChild(i) < heap.size() && heap.get(leftChild(i)).comparePriority(heap.get(i)) > 0)
			max = leftChild(i);
		if (rightChild(i) < heap.size() && heap.get(rightChild(i)).comparePriority(heap.get(max)) > 0)
			max = rightChild(i);

		if (max != i) {
			swap(i, max);
			siftDown(max);
		}
	}

	public void put(HashCourse materia) {
		if (indices.exists(materia.id)) {
			throw new IllegalArgumentException("course " + materia.id + " is already in the heap");
		}
		heap.add(materia);
		indices.insert(materia.id, new CourseIndexRecord(materia, size));
		siftUp(size);
		size++;
		lookingGlass();
	}

	public HashCourse peek() {
		if (size == 0) {
			throw new NoSuchElementException();
		}
		return heap.get(0);
	}

	public HashCourse extractMax() {
		HashCourse max = peek();
		swap(0, size - 1);
		indices.delete(heap.getLast().id);
		heap.remove(size - 1);

		size--;
		if (size > 0) {
			siftDown(0);
		}
		lookingGlass();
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

	public HashCourse extractMaxAvailableGivenMaximumCredits(int credits) {
		DynamicArray<HashCourse> removed = new DynamicArray<>();

		while (size > 0 && peek().isAvailable() && peek().credits > credits) {
			HashCourse r = extractMax();
			removed.add(r);
		}

		HashCourse out = null;
		if (size > 0 && peek().isAvailable()) {
			out = extractMax();
		}

		for (int i = 0; i < removed.size(); i++) {
			put(removed.get(i));
		}

		return out;
	}

	public int size() {
		return size;
	}

	private void lookingGlass() {
		if (!verbose) {
			return;
		}

		StringBuilder sb = new StringBuilder();
		sb.append("Estado del Heap (hash):\n");
		for (int i = 0; i < heap.size(); i++) {
			sb.append(heap.get(i).getId()).append(" ");
		}
		IO.println(sb.toString());
	}
}

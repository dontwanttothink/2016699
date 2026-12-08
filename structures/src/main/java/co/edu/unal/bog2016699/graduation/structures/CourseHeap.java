package co.edu.unal.bog2016699.graduation.structures;

import java.util.NoSuchElementException;

public class CourseHeap<C extends PrioritizedCourse<C>> {
	private final boolean verbose;
	private final int id;
	private final DynamicArray<C> heap = new DynamicArray<>();
	private int size = 0;

	public CourseHeap() {
		this(false, -1);
	}

	public CourseHeap(boolean verbose) {
		this(verbose, -1);
	}

	/** {@code id} negativo significa que el heap no tiene identificador. */
	public CourseHeap(boolean verbose, int id) {
		this.verbose = verbose;
		this.id = id;
	}

	public int getId() {
		return id;
	}

	protected String label() {
		return id < 0 ? "Estado del Heap:" : "Estado del Heap " + id + ":";
	}

	/**
	 * Se llama cada vez que un curso queda en la posición {@code index} del
	 * arreglo.
	 */
	protected void moved(C course, int index) {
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
		C temp = heap.get(i);
		heap.set(i, heap.get(j));
		heap.set(j, temp);
		moved(heap.get(i), i);
		moved(heap.get(j), j);
	}

	protected void siftUp(int i) {
		if (i == 0 || heap.get(i).comparePriority(heap.get(parent(i))) <= 0)
			return;
		swap(i, parent(i));
		siftUp(parent(i));
	}

	protected void siftDown(int i) {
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

	public void put(C materia) {
		heap.add(materia);
		moved(materia, size);
		siftUp(size);
		size++;
		lookingGlass();
	}

	public C peek() {
		if (size == 0) {
			throw new NoSuchElementException();
		}
		return heap.get(0);
	}

	public C extractMax() {
		C max = peek();
		swap(0, size - 1);
		heap.remove(size - 1);

		size--;
		if (size > 0) {
			siftDown(0);
		}
		lookingGlass();
		return max;
	}

	public C extractMaxAvailableGivenMaximumCredits(int credits) {
		DynamicArray<C> removed = new DynamicArray<>();

		while (size > 0 && peek().isAvailable() && peek().getCredits() > credits) {
			C r = extractMax();
			removed.add(r);
		}

		C out = null;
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

	protected void lookingGlass() {
		if (!verbose) {
			return;
		}

		StringBuilder sb = new StringBuilder(label()).append("\n");
		for (int i = 0; i < heap.size(); i++) {
			sb.append(heap.get(i).getId()).append(" ");
		}
		IO.println(sb.toString());
	}
}

package co.edu.unal.bog2016699.graduation.structures;

import static java.util.Objects.requireNonNull;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToIntFunction;

public class HashSet<T> implements Iterable<T> {
	int a;
	int b;

	static int PRIME = 1000000009;

	int size = 0;
	ToIntFunction<T> keyOfFunction;

	private final boolean verbose;

	private DynamicArray<T>[] table;

	public HashSet(ToIntFunction<T> keyOf) {
		this(keyOf, false);
	}

	public HashSet(ToIntFunction<T> keyOf, boolean verbose) {
		this.keyOfFunction = keyOf;
		this.verbose = verbose;
		initializeHashing(2);
	}

	private int keyOf(T value) {
		return keyOfFunction.applyAsInt(value);
	}

	@SuppressWarnings("unchecked")
	private void initializeHashing(int tableSize) {
		a = ThreadLocalRandom.current().nextInt(1, PRIME);
		b = ThreadLocalRandom.current().nextInt(PRIME);
		table = (DynamicArray<T>[]) new DynamicArray[tableSize];
		size = 0;
	}

	private void resizeIfNecessary() {
		double loadFactor = (double) size / table.length;
		if (loadFactor < 0.9) {
			return;
		}

		DynamicArray<T>[] oldTable = table;
		initializeHashing(table.length * 2);

		for (DynamicArray<T> bucket : oldTable) {
			if (bucket == null) {
				continue;
			}

			for (T value : bucket) {
				place(value);
			}
		}
	}

	private int hash(int key) {
		return Math.floorMod(((long) a * key + b), PRIME) % table.length;
	}

	private int hash(T value) {
		return hash(keyOf(value));
	}

	public void insert(T value) {
		requireNonNull(value);

		if (exists(value)) {
			return;
		}

		place(value);
		resizeIfNecessary();
		lookingGlass();
	}

	private void place(T value) {
		int bucketIdx = hash(value);
		if (table[bucketIdx] == null) {
			table[bucketIdx] = new DynamicArray<T>();
		}
		table[bucketIdx].add(value);
		++size;
	}

	public void delete(T value) {
		int bucketIdx = hash(value);
		DynamicArray<T> bucket = table[bucketIdx];

		if (bucket == null) {
			return;
		}

		for (int i = 0; i < bucket.size(); ++i) {
			if (bucket.get(i).equals(value)) {
				bucket.removeBySwapping(i);
				--size;
				lookingGlass();
				return;
			}
		}
	}

	public boolean exists(T value) {
		requireNonNull(value);

		DynamicArray<T> bucket = table[hash(value)];
		if (bucket == null) {
			return false;
		}

		for (T item : bucket) {
			if (value.equals(item)) {
				return true;
			}
		}
		return false;
	}

	public int size() {
		return size;
	}

	@Override
	public Iterator<T> iterator() {
		return new Iterator<T>() {
			private int bucket = 0;
			private Iterator<T> current = null;

			private void advance() {
				while ((current == null || !current.hasNext()) && bucket < table.length) {
					DynamicArray<T> next = table[bucket++];
					current = next == null ? null : next.iterator();
				}
			}

			@Override
			public boolean hasNext() {
				advance();
				return current != null && current.hasNext();
			}

			@Override
			public T next() {
				if (!hasNext()) {
					throw new NoSuchElementException();
				}
				return current.next();
			}
		};
	}

	private void lookingGlass() {
		if (!verbose) {
			return;
		}

		IO.println("Estado del HashSet:");
		for (DynamicArray<T> bucket : table) {
			if (bucket == null) {
				IO.println("null");
				continue;
			}

			for (T value : bucket) {
				IO.print(keyOf(value) + " ");
			}
			IO.println();
		}
	}
}

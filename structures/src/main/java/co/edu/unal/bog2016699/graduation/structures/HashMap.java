package co.edu.unal.bog2016699.graduation.structures;

import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;

class Entry<V> {
	int key;
	V value;

	Entry(int key, V value) {
		this.key = key;
		this.value = value;
	}
}

public class HashMap<T> {
	int a;
	int b;

	static int PRIME = 1000000009;

	int size = 0;

	private final boolean verbose;

	private DynamicArray<Entry<T>>[] table;

	public HashMap(boolean verbose) {
		this.verbose = verbose;
		initializeHashing(2);
	}

	@SuppressWarnings("unchecked")
	private void initializeHashing(int tableSize) {
		a = ThreadLocalRandom.current().nextInt(1, PRIME);
		b = ThreadLocalRandom.current().nextInt(PRIME);
		table = (DynamicArray<Entry<T>>[]) new DynamicArray[tableSize];
		size = 0;
	}

	private void resizeIfNecessary() {
		double loadFactor = (double) size / table.length;
		if (loadFactor < 0.9) {
			return;
		}

		DynamicArray<Entry<T>>[] oldTable = table;
		initializeHashing(table.length * 2);

		for (DynamicArray<Entry<T>> bucket : oldTable) {
			if (bucket == null) {
				continue;
			}

			for (Entry<T> entry : bucket) {
				place(entry.key, entry.value);
			}
		}
	}

	private int hash(int key) {
		return Math.floorMod(((long) a * key + b), PRIME) % table.length;
	}

	public void insert(int key, T value) {
		Entry<T> existing = maybeGetEntry(key);
		if (existing != null) {
			existing.value = value;
			return;
		}

		place(key, value);
		resizeIfNecessary();
		lookingGlass();
	}

	private void place(int key, T value) {
		int bucketIdx = hash(key);
		if (table[bucketIdx] == null) {
			table[bucketIdx] = new DynamicArray<Entry<T>>();
		}
		table[bucketIdx].add(new Entry<T>(key, value));
		++size;
	}

	public void delete(int key) {
		int bucketIdx = hash(key);
		DynamicArray<Entry<T>> bucket = table[bucketIdx];

		if (bucket == null) {
			return;
		}

		for (int i = 0; i < bucket.size(); ++i) {
			Entry<T> entry = bucket.get(i);
			if (entry.key == key) {
				bucket.removeBySwapping(i);
				lookingGlass();
				return;
			}
		}
	}

	private Entry<T> maybeGetEntry(int key) {
		DynamicArray<Entry<T>> bucket = table[hash(key)];
		if (bucket == null) {
			return null;
		}

		for (Entry<T> entry : bucket) {
			if (entry.key == key) {
				return entry;
			}
		}

		return null;
	}

	public T maybeGet(int key) {
		Entry<T> entry = maybeGetEntry(key);
		return entry == null ? null : entry.value;
	}

	public boolean exists(int key) {
		return maybeGet(key) != null;
	}

	public T get(int key) {
		T maybeOut = maybeGet(key);
		if (maybeOut == null) {
			throw new NoSuchElementException();
		}
		return maybeOut;
	}

	private void lookingGlass() {
		if (!verbose) {
			return;
		}

		IO.println("Estado del HashMap:");
		for (DynamicArray<Entry<T>> bucket : table) {
			if (bucket == null) {
				IO.println("null");
				continue;
			}

			for (Entry<T> entry : bucket) {
				IO.print(entry.key + " ");
			}
			IO.println();
		}
	}
}

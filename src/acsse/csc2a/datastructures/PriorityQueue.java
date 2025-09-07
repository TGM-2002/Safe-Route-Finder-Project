package acsse.csc2a.datastructures;

import java.util.*;

public class PriorityQueue<T> {
    private final List<T> heap;
    private final Comparator<? super T> comparator;

    // Constructor with a custom comparator
    public PriorityQueue(Comparator<? super T> comparator) {
        this.comparator = comparator;
        this.heap = new ArrayList<>();
    }

    // Constructor with a collection
    public PriorityQueue(Collection<? extends T> collection) {
        this(null, collection); // Calls the main constructor with null comparator
    }

    // Constructor with both a custom comparator and a collection
    public PriorityQueue(Comparator<? super T> comparator, Collection<? extends T> collection) {
        this.comparator = comparator;
        this.heap = new ArrayList<>();
        for (T item : collection) {
            add(item); // Adds elements from the collection
        }
    }

    // Adds an element to the queue, maintaining heap order
    public boolean add(T element) {
        if (element == null) throw new NullPointerException("Element cannot be null");
        heap.add(element);
        siftUp(heap.size() - 1); // Reorder to maintain heap property
        return true;
    }

    // Offers an element (similar to add) and returns true if successful
    public boolean offer(T element) {
        return add(element);
    }

    // Removes and returns the root element (the minimum element)
    public T poll() {
        if (heap.isEmpty()) return null;
        T result = heap.get(0); // Root element
        T last = heap.remove(heap.size() - 1); // Removes the last element
        if (!heap.isEmpty()) {
            heap.set(0, last); // Puts the last element at the root
            siftDown(0); // Reorder the heap from the root
        }
        return result;
    }

    // Returns the root element without removing it
    public T peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    // Returns the size of the priority queue
    public int size() {
        return heap.size();
    }

    // Checks if the queue is empty
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    // Clears the queue
    public void clear() {
        heap.clear();
    }

    // Removes a specific element from the queue
    public boolean remove(T element) {
        int index = heap.indexOf(element); // Find index of the element
        if (index == -1) return false;

        int lastIndex = heap.size() - 1;
        if (index != lastIndex) {
            heap.set(index, heap.remove(lastIndex)); // Replace the element with the last element
            siftDown(index); // Reorder the heap after replacement
            siftUp(index); // Ensure the heap property is maintained
        } else {
            heap.remove(index); // Element is the last one, just remove it
        }

        return true;
    }

    // Checks if the queue contains the specified element
    public boolean contains(T element) {
        return heap.contains(element);
    }

    // Converts the heap to an array
    public Object[] toArray() {
        return heap.toArray();
    }

    // Helper method to move an element up the heap
    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2; // Parent index
            if (compare(heap.get(idx), heap.get(parent)) < 0) { // Compare with parent
                swap(idx, parent); // Swap if out of order
                idx = parent; // Continue up the heap
            } else break; // Stop if no swap is needed
        }
    }

    // Helper method to move an element down the heap
    private void siftDown(int idx) {
        int size = heap.size();
        while (idx < size) {
            int left = 2 * idx + 1; // Left child index
            int right = 2 * idx + 2; // Right child index
            int smallest = idx; // Assume current index is smallest

            // Compare with left child
            if (left < size && compare(heap.get(left), heap.get(smallest)) < 0) {
                smallest = left;
            }
            // Compare with right child
            if (right < size && compare(heap.get(right), heap.get(smallest)) < 0) {
                smallest = right;
            }

            // If the smallest is not the current element, swap
            if (smallest != idx) {
                swap(idx, smallest);
                idx = smallest; // Continue down the heap
            } else break; // Stop if no swap is needed
        }
    }

    // Compares two elements, using either a provided comparator or natural ordering
    private int compare(T a, T b) {
        if (comparator != null) {
            return comparator.compare(a, b); // Use comparator if provided
        } else {
            @SuppressWarnings("unchecked")
            Comparable<? super T> cmpA = (Comparable<? super T>) a;
            return cmpA.compareTo(b); // Use natural ordering
        }
    }

    // Swaps two elements in the heap
    private void swap(int i, int j) {
        T tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}


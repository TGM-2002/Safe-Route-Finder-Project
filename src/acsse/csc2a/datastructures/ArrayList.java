package acsse.csc2a.datastructures;

import java.io.Serializable;
import java.util.*;

import java.io.Serializable;
import java.util.*;

public class ArrayList<T> implements List<T>, Serializable {
    private static final long serialVersionUID = 1L; // Ensures that the class can be serialized correctly
    private static final int DEFAULT_CAPACITY = 10; // Default capacity for the array
    private T[] elements; // The underlying array to store elements
    private int size = 0; // The current size of the list

    // Default constructor initializes the elements array with default capacity
    @SuppressWarnings("unchecked")
    public ArrayList() {
        elements = (T[]) new Object[DEFAULT_CAPACITY]; // Creates an array of objects and casts it to the correct type
    }

    // Ensures the list has enough capacity to accommodate additional elements
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCapacity = elements.length * 2; // Double the capacity when needed
            elements = Arrays.copyOf(elements, newCapacity); // Create a new array with larger capacity
        }
    }

    @Override
    public int size() {
        return size; // Returns the current size of the list
    }

    @Override
    public boolean isEmpty() {
        return size == 0; // Checks if the list is empty
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0; // Checks if the element exists in the list
    }

    @Override
    public Iterator<T> iterator() {
        return listIterator(); // Returns an iterator for the list
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elements, size); // Returns an array containing all the elements in the list
    }

    // Converts the list to an array of the specified type
    @SuppressWarnings("unchecked")
    @Override
    public <E> E[] toArray(E[] a) {
        if (a.length < size) {
            return (E[]) Arrays.copyOf(elements, size, a.getClass()); // Creates a new array if the given array is too small
        }
        System.arraycopy(elements, 0, a, 0, size); // Copies elements into the given array
        if (a.length > size) a[size] = null; // Sets the remaining elements in the array to null
        return a;
    }

    @Override
    public boolean add(T element) {
        ensureCapacity(size + 1); // Ensures there is enough capacity for the new element
        elements[size++] = element; // Adds the element at the end of the list and increments the size
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o); // Finds the index of the element to remove
        if (index >= 0) {
            remove(index); // Removes the element if it exists
            return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) return false; // Checks if all elements from the collection are in the list
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        for (T item : c) add(item); // Adds all elements from the collection
        return !c.isEmpty();
    }

    @Override
    public boolean addAll(int index, Collection<? extends T> c) {
        checkIndexForAdd(index); // Validates the index for adding elements
        Object[] arr = c.toArray(); // Converts the collection to an array
        ensureCapacity(size + arr.length); // Ensures there is enough capacity
        System.arraycopy(elements, index, elements, index + arr.length, size - index); // Shifts elements to make room for new elements
        for (int i = 0; i < arr.length; i++) {
            elements[index + i] = (T) arr[i]; // Inserts elements from the collection
        }
        size += arr.length; // Updates the size of the list
        return arr.length > 0; // Returns true if elements were added
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object o : c) {
            while (remove(o)) modified = true; // Removes elements from the list if they exist
        }
        return modified; // Returns true if any element was removed
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        for (int i = 0; i < size; i++) {
            if (!c.contains(elements[i])) {
                remove(i); // Removes elements not in the given collection
                i--;
                modified = true;
            }
        }
        return modified; // Returns true if the list was modified
    }

    @Override
    public void clear() {
        Arrays.fill(elements, 0, size, null); // Fills the array with null values
        size = 0; // Resets the size of the list
    }

    @Override
    public T get(int index) {
        checkIndex(index); // Validates the index
        return elements[index]; // Returns the element at the specified index
    }

    @Override
    public T set(int index, T element) {
        checkIndex(index); // Validates the index
        T old = elements[index]; // Stores the old element
        elements[index] = element; // Replaces the element at the specified index
        return old; // Returns the old element
    }

    @Override
    public void add(int index, T element) {
        checkIndexForAdd(index); // Validates the index for insertion
        ensureCapacity(size + 1); // Ensures there is enough capacity
        System.arraycopy(elements, index, elements, index + 1, size - index); // Shifts elements to make room for the new one
        elements[index] = element; // Inserts the new element
        size++; // Increments the size
    }

    @Override
    public T remove(int index) {
        checkIndex(index); // Validates the index
        T old = elements[index]; // Stores the element to be removed
        System.arraycopy(elements, index + 1, elements, index, size - index - 1); // Shifts elements to fill the gap
        elements[--size] = null; // Removes the last element and reduces the size
        return old; // Returns the removed element
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(elements[i], o)) return i; // Finds the index of the element
        }
        return -1; // Returns -1 if the element is not found
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            if (Objects.equals(elements[i], o)) return i; // Finds the last index of the element
        }
        return -1; // Returns -1 if the element is not found
    }

    @Override
    public ListIterator<T> listIterator() {
        return listIterator(0); // Returns a list iterator starting from the beginning
    }

    @Override
    public ListIterator<T> listIterator(int index) {
        checkIndexForAdd(index); // Validates the index
        return new ListIterator<T>() {
            int cursor = index; // The current position in the list
            int lastRet = -1; // The last returned element's index

            @Override
            public boolean hasNext() {
                return cursor != size; // Checks if there are more elements ahead
            }

            @Override
            public T next() {
                int i = cursor;
                if (i >= size) throw new NoSuchElementException(); // Throws exception if there are no more elements
                cursor = i + 1;
                lastRet = i;
                return elements[i];
            }

            @Override
            public boolean hasPrevious() {
                return cursor != 0; // Checks if there are elements before
            }

            @Override
            public T previous() {
                int i = cursor - 1;
                if (i < 0) throw new NoSuchElementException(); // Throws exception if there are no previous elements
                cursor = i;
                lastRet = i;
                return elements[i];
            }

            @Override
            public int nextIndex() {
                return cursor; // Returns the index of the next element
            }

            @Override
            public int previousIndex() {
                return cursor - 1; // Returns the index of the previous element
            }

            @Override
            public void remove() {
                if (lastRet < 0) throw new IllegalStateException(); // Throws exception if nothing has been returned yet
                ArrayList.this.remove(lastRet); // Removes the last returned element
                cursor = lastRet;
                lastRet = -1;
            }

            @Override
            public void set(T e) {
                if (lastRet < 0) throw new IllegalStateException(); // Throws exception if nothing has been returned yet
                elements[lastRet] = e; // Sets the element at the last returned index
            }

            @Override
            public void add(T e) {
                ArrayList.this.add(cursor++, e); // Adds a new element at the current cursor position
                lastRet = -1; // Resets last returned element
            }
        };
    }

    @Override
    public List<T> subList(int fromIndex, int toIndex) {
        checkIndex(fromIndex); // Validates the from index
        checkIndex(toIndex - 1); // Validates the to index
        ArrayList<T> sub = new ArrayList<>();
        for (int i = fromIndex; i < toIndex; i++) {
            sub.add(elements[i]); // Copies the elements from the sublist range
        }
        return sub;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true; // Checks if it is the same object
        if (!(o instanceof List)) return false; // Ensures the object is a list
        List<?> other = (List<?>) o;
        if (other.size() != this.size) return false; // Compares sizes
        Iterator<T> it1 = iterator();
        Iterator<?> it2 = other.iterator();
        while (it1.hasNext() && it2.hasNext()) {
            if (!Objects.equals(it1.next(), it2.next())) return false; // Compares each element
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 1;
        for (T e : this) {
            hash = 31 * hash + (e == null ? 0 : e.hashCode()); // Generates a hash code based on the elements
        }
        return hash;
    }

    // Helper method to validate an index for access
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size); // Throws exception if index is invalid
        }
    }

    // Helper method to validate an index for insertion
    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size); // Throws exception if index is invalid
        }
    }
}

/*
réalisé par Mohamed Raiss El Fenni
numéro d’étudiant : 300296996

*/


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PriorityQueue1<E extends LabelledPoint> implements PriorityQueueIF<E> {
    private List<E> heap;
    private int capacity;

    public PriorityQueue1(int capacity) {
        this.capacity = capacity;
        this.heap = new ArrayList<>(capacity);
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            return false;
        }

        if (heap.size() < capacity) {
            heap.add(element);
            sortHeap(); // Sort the heap after adding an element
        } else {
            if (element.getKey() < heap.get(heap.size() - 1).getKey()) {
                heap.set(heap.size() - 1, element);
                sortHeap(); // Sort the heap after replacing the maximum element
            }
        }

        return true;
    }

    @Override
    public E poll() {
        if (heap.isEmpty()) {
            return null;
        }

        E root = heap.remove(heap.size() - 1); // Remove and return the maximum element
        return root;
    }

    @Override
    public E peek() {
        if (heap.isEmpty()) {
            return null;
        }
        return heap.get(heap.size() - 1); // Return the maximum element
    }

    @Override
    public int size() {
        return heap.size();
    }

    @Override
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    private void sortHeap() {
        // Sort the heap in ascending order based on the key
        heap.sort(Comparator.comparingDouble(LabelledPoint::getKey));
    }
}

// Rumeysa Çevik

public class Queue<T> {
    private Object[] list;
    private int head;
    private int tail;
    private int size;

    public Queue() {
        list = new Object[16];
        head = 0;
        tail = 0;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Adds an element to the back of the queue.
    public void enqueue(T item) {
        if (size == list.length) {
            resize(list.length * 2);
        }
        list[tail] = item;
        tail = (tail + 1) % list.length;
        size++;
    }

    @SuppressWarnings("unchecked")
    //Removes and returns the front element. Returns null if empty.
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }

        T item = (T) list[head];
        list[head] = null;
        head = (head + 1) % list.length;
        size--;
        // Shrink array when mostly empty(but keep a minimum capacity).
        if (list.length > 16 && size <= list.length / 4) {
            resize(list.length / 2);
        }

        return item;
    }
    // Rebuilds internal storage while preserving queue order.
    private void resize(int newCapacity) {
        Object[] newList = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newList[i] = list[(head + i) % list.length];
        }
        list = newList;
        head = 0;
        tail = size;
    }
}

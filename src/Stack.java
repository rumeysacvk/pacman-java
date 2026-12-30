// Rumeysa Çevik

public class Stack<T> {
    private Object[] list;
    private int size;

    public Stack() {
        list = new Object[16];
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        list = new Object[16];
        size = 0;
    }

    public void push(T item) {
        if (size == list.length) {
            resize(list.length * 2);
        }
        list[size] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) {
            return null;
        }

        size--;
        T item = (T) list[size];
        list[size] = null;

        if (list.length > 16 && size <= list.length / 4) {
            resize(list.length / 2);
        }

        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) list[size - 1];
    }

    private void resize(int newCapacity) {
        Object[] newList = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newList[i] = list[i];
        }
        list = newList;
    }
}

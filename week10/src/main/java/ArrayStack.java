import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ArrayStack<T> implements Stack<T> {
    private final ArrayList<T> items = new ArrayList<>();
    public void push(T value) { items.add(Objects.requireNonNull(value)); }
    public T pop() { if(isEmpty()) throw new NoSuchElementException("Stack is empty"); return items.remove(items.size()-1); }
    public T peek() { if(isEmpty()) throw new NoSuchElementException("Stack is empty"); return items.get(items.size()-1); }
    public boolean isEmpty() { return items.isEmpty(); }
    public int size() { return items.size(); }
}

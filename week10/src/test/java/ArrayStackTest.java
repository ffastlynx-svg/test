import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
class ArrayStackTest {
    @Test void lifo(){ Stack<Integer> s=new ArrayStack<>();s.push(1);s.push(2);assertEquals(2,s.pop());assertEquals(1,s.pop());assertTrue(s.isEmpty()); }
    @Test void peekDoesNotRemove(){ Stack<String> s=new ArrayStack<>();s.push("a");assertEquals("a",s.peek());assertEquals(1,s.size()); }
    @Test void doubleValues(){ Stack<Double> s=new ArrayStack<>();s.push(1.25);assertEquals(1.25,s.pop()); }
    @Test void empty(){ Stack<Integer> s=new ArrayStack<>();assertThrows(NoSuchElementException.class,s::pop);assertThrows(NoSuchElementException.class,s::peek); }
    @Test void sizeAndReuse(){ Stack<Integer> s=new ArrayStack<>();assertEquals(0,s.size());for(int i=0;i<100;i++)s.push(i);assertEquals(100,s.size());for(int i=99;i>=0;i--)assertEquals(i,s.pop());s.push(42);assertEquals(42,s.pop()); }
    @Test void nullRejected(){ Stack<String> s=new ArrayStack<>();assertThrows(NullPointerException.class,()->s.push(null)); }
}

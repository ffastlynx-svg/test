public class StackDemo {
    static <T> void show(T first,T second) {
        Stack<T> stack=new ArrayStack<>();
        stack.push(first); stack.push(second);
        System.out.println("peek="+stack.peek()+", size="+stack.size());
        System.out.println("pop="+stack.pop()+", pop="+stack.pop()+", empty="+stack.isEmpty());
    }
    public static void main(String[] args) {
        System.out.println("Integer:"); show(10,20);
        System.out.println("Double:"); show(1.5,2.5);
        System.out.println("String:"); show("first","second");
    }
}

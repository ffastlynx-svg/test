public class NumberTypes {
    public static void main(String[] args) {
        // Знаковые целые: n бит, диапазон от -2^(n-1) до 2^(n-1)-1.
        // byte — 8 бит, short — 16, int — 32, long — 64.
        System.out.println("byte: " + Byte.MIN_VALUE + " ... " + Byte.MAX_VALUE);
        System.out.println("short: " + Short.MIN_VALUE + " ... " + Short.MAX_VALUE);
        System.out.println("int: " + Integer.MIN_VALUE + " ... " + Integer.MAX_VALUE);
        System.out.println("long: " + Long.MIN_VALUE + " ... " + Long.MAX_VALUE);

        // float (32 бита): 1 бит знака, 8 порядка, 23 дробной части.
        // Максимум: (2 - 2^(-23)) * 2^127; минимум конечный — его отрицание.
        System.out.println("float: " + (-Float.MAX_VALUE) + " ... " + Float.MAX_VALUE);
        // MIN_VALUE — минимальное положительное ненулевое число 2^(-149).
        System.out.println("float MIN_VALUE: " + Float.MIN_VALUE);

        // double (64 бита): 1 бит знака, 11 порядка, 52 дробной части.
        // Максимум: (2 - 2^(-52)) * 2^1023; минимум конечный — его отрицание.
        System.out.println("double: " + (-Double.MAX_VALUE) + " ... " + Double.MAX_VALUE);
        // MIN_VALUE — минимальное положительное ненулевое число 2^(-1074).
        System.out.println("double MIN_VALUE: " + Double.MIN_VALUE);

        // char — 16-битная беззнаковая кодовая единица UTF-16: от 0 до 2^16-1.
        System.out.println("char: " + (int) Character.MIN_VALUE + " ... " + (int) Character.MAX_VALUE);
        // boolean имеет только true и false, поэтому числового диапазона нет.
    }
}

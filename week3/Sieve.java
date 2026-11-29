import java.util.Scanner;
public class Sieve {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Верхняя граница: "); int n = sc.nextInt();
        if (n < 2) { System.out.println("Простых чисел нет"); return; }
        boolean[] composite = new boolean[n + 1];
        for (int p = 2; p <= n / p; p++) {
            if (!composite[p]) {
                for (long k = (long) p * p; k <= n; k += p) composite[(int) k] = true;
            }
        }
        System.out.print("Простые числа: ");
        for (int i = 2; i <= n; i++) if (!composite[i]) System.out.print(i + " ");
        System.out.println();
    }
}

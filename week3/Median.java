import java.util.Arrays;
import java.util.Scanner;
public class Median {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in).useLocale(java.util.Locale.US);
        System.out.print("Количество чисел: "); int n = sc.nextInt();
        if (n <= 0) { System.out.println("Массив пуст"); return; }
        double[] a = new double[n];
        System.out.print("Числа: "); for (int i = 0; i < n; i++) a[i] = sc.nextDouble();
        Arrays.sort(a);
        double median = n % 2 == 1 ? a[n / 2] : a[n / 2 - 1] / 2 + a[n / 2] / 2;
        System.out.println("Медиана: " + median);
    }
}

import java.util.Scanner;
public class MaxCount {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in).useLocale(java.util.Locale.US);
        System.out.print("Количество чисел: "); int n = sc.nextInt();
        if (n <= 0) { System.out.println("Массив пуст"); return; }
        double[] a = new double[n];
        System.out.print("Числа: "); for (int i = 0; i < n; i++) a[i] = sc.nextDouble();
        double max = a[0]; int count = 0;
        for (double v : a) if (v > max) max = v;
        for (double v : a) if (v == max) count++;
        System.out.println("Максимум: " + max + "; количество: " + count);
    }
}

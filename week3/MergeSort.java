import java.util.Arrays;
import java.util.Scanner;
public class MergeSort {
    public static void mergeSort(double[] a) { sort(a, new double[a.length], 0, a.length); }
    private static void sort(double[] a, double[] tmp, int l, int r) {
        if (r - l <= 1) return;
        int m = l + (r - l) / 2;
        sort(a, tmp, l, m); sort(a, tmp, m, r);
        int i = l, j = m, k = l;
        while (i < m && j < r) tmp[k++] = Double.compare(a[i], a[j]) <= 0 ? a[i++] : a[j++];
        while (i < m) tmp[k++] = a[i++];
        while (j < r) tmp[k++] = a[j++];
        for (k = l; k < r; k++) a[k] = tmp[k];
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in).useLocale(java.util.Locale.US);
        System.out.print("Количество чисел: "); int n = sc.nextInt();
        if (n < 0) { System.out.println("Некорректный размер"); return; }
        double[] a = new double[n];
        System.out.print("Числа: "); for (int i = 0; i < n; i++) a[i] = sc.nextDouble();
        mergeSort(a); System.out.println(Arrays.toString(a));
    }
}

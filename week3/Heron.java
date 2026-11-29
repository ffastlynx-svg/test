import java.util.Scanner;
public class Heron {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in).useLocale(java.util.Locale.US);
        System.out.print("Число: "); double a = sc.nextDouble();
        if (!Double.isFinite(a) || a < 0) { System.out.println("Корень не определен"); return; }
        double x = a == 0 ? 0 : Math.max(1, a);
        if (a > 0) {
            double next = (x + a / x) / 2;
            while (Math.abs(next - x) > 1e-12 * next) {
                x = next; next = (x + a / x) / 2;
            }
            x = next;
        }
        System.out.println("Квадратный корень: " + x);
    }
}

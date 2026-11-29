import java.util.Locale;
import java.util.Scanner;

public class Dodecahedron {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in).useLocale(Locale.US);
        System.out.print("Введите длину ребра: ");
        double a = scanner.nextDouble();
        if (a <= 0 || !Double.isFinite(a)) {
            System.out.println("Длина ребра должна быть положительным конечным числом.");
        } else {
            double volume = (15 + 7 * Math.sqrt(5)) / 4 * Math.pow(a, 3);
            System.out.printf(Locale.US, "Объем додекаэдра = %.6f%n", volume);
        }
        scanner.close();
    }
}

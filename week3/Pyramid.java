import java.util.Scanner;
public class Pyramid {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Pyramid height: "); int h = sc.nextInt();
        if (h <= 0) { System.out.println("Некорректная высота"); return; }
        for (int i = 1; i <= h; i++) {
            for (int j = 0; j < h - i; j++) System.out.print(" ");
            for (int j = 0; j < i; j++) System.out.print("#");
            System.out.print("  ");
            for (int j = 0; j < i; j++) System.out.print("#");
            System.out.println();
        }
    }
}

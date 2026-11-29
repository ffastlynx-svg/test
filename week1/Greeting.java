import java.util.Scanner;

public class Greeting {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите имя: ");
        String user = scanner.nextLine();
        System.out.println("Привет, " + user + "!");
        scanner.close();
    }
}

import java.util.Scanner;
public class Age {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Возраст: "); int age = sc.nextInt();
        if (age < 0) { System.out.println("Некорректный возраст"); return; }
        int last = age % 10, lastTwo = age % 100;
        String word;
        if (lastTwo >= 11 && lastTwo <= 14) word = "лет";
        else if (last == 1) word = "год";
        else if (last >= 2 && last <= 4) word = "года";
        else word = "лет";
        System.out.println(age + " " + word);
    }
}

import java.util.Scanner;
public class MonthDays {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Месяц и год: "); int month = sc.nextInt(), year = sc.nextInt();
        if (year <= 0) { System.out.println("Некорректный год"); return; }
        boolean leap = year % 400 == 0 || (year % 4 == 0 && year % 100 != 0);
        int days;
        switch (month) {
            case 2: days = leap ? 29 : 28; break;
            case 4: case 6: case 9: case 11: days = 30; break;
            case 1: case 3: case 5: case 7: case 8: case 10: case 12: days = 31; break;
            default: System.out.println("Некорректный месяц"); return;
        }
        System.out.println("Количество дней: " + days);
    }
}

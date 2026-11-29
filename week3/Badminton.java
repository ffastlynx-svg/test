import java.util.Scanner;
public class Badminton {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("День недели (1–7): "); int day = sc.nextInt();
        System.out.print("Температура (жарко/тепло/холодно): "); String temp = sc.next();
        System.out.print("Погода (ясно/облачно/дождь/снег/град): "); String sky = sc.next();
        System.out.print("Ветер (есть/нет): "); String wind = sc.next();
        System.out.print("Влажность (высокая/низкая): "); String humidity = sc.next();
        // Хорошая погода: тепло, ясно или облачно, нет ветра, низкая влажность.
        boolean play = day == 7 && temp.equalsIgnoreCase("тепло")
                && (sky.equalsIgnoreCase("ясно") || sky.equalsIgnoreCase("облачно"))
                && wind.equalsIgnoreCase("нет") && humidity.equalsIgnoreCase("низкая");
        System.out.println(play ? "Да" : "Нет");
    }
}

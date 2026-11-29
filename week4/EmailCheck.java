import java.util.Scanner;
public class EmailCheck {
 public static void main(String[] args){String s=new Scanner(System.in).nextLine();System.out.println(s.matches("[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}"));}
}

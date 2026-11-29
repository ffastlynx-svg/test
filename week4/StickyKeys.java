import java.util.Scanner;
public class StickyKeys {public static void main(String[] args){Scanner s=new Scanner(System.in);while(s.hasNextLine())System.out.println(s.nextLine().replaceAll("(.)\\1{2,}","$1"));}}

import java.util.Scanner;
public class Occurrences {
 public static void main(String[] args) {
  Scanner s=new Scanner(System.in); System.out.print("Что ищем: "); String needle=s.nextLine();
  System.out.print("N: "); int n=Integer.parseInt(s.nextLine()); int count=0;
  if(needle.isEmpty() || n<0){System.out.println("Некорректный ввод");return;}
  System.out.println("Где ищем:");
  for(int i=0;i<n;i++){String line=s.nextLine(); int pos=0; while((pos=line.indexOf(needle,pos))>=0){count++;pos++;}}
  System.out.println(count);
 }
}

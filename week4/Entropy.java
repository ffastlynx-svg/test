import java.util.Scanner;
public class Entropy {
 public static double entropy(String s){int[] counts=new int[65536]; for(int i=0;i<s.length();i++) counts[s.charAt(i)]++; double h=0; for(int c:counts)if(c>0){double p=(double)c/s.length();h-=p*Math.log(p)/Math.log(2);}return h;}
 public static void main(String[] args){System.out.print("Строка: ");System.out.printf(java.util.Locale.US,"%.2f%n",entropy(new Scanner(System.in).nextLine()));}
}

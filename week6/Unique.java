import java.util.*;
public class Unique {public static void main(String[]args){Set<Integer>a=new LinkedHashSet<>();String s=new Scanner(System.in).nextLine().trim();if(!s.isEmpty())for(String x:s.split("[,\\s]+"))a.add(Integer.parseInt(x));System.out.println(a);}}

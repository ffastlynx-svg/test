import java.util.*;
public class Permutations {
    public static List<List<Integer>> perms(List<Integer> a){
        List<List<Integer>> out=new ArrayList<>(); visit(a,new boolean[a.size()],new ArrayList<>(),out); return out;
    }
    private static void visit(List<Integer> a,boolean[] used,List<Integer> prefix,List<List<Integer>> out){
        if(prefix.size()==a.size()){out.add(new ArrayList<>(prefix));return;}
        Set<Integer> seen=new HashSet<>();
        for(int j=0;j<a.size();j++) if(!used[j]&&seen.add(a.get(j))){
            used[j]=true;prefix.add(a.get(j));visit(a,used,prefix,out);prefix.remove(prefix.size()-1);used[j]=false;
        }
    }
    public static void main(String[] args){List<Integer>a=new ArrayList<>();String s=new Scanner(System.in).nextLine().trim();if(!s.isEmpty())for(String x:s.split("[,\\s]+"))a.add(Integer.parseInt(x));System.out.println(perms(a));}
}

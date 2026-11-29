import java.nio.file.*;import java.io.*;
public class FileEntropy {
 public static double entropy(Path path)throws IOException{double[] counts=new double[65536];long total=0;try(Reader r=Files.newBufferedReader(path)){char[] b=new char[8192];int n;while((n=r.read(b))!=-1){for(int i=0;i<n;i++)counts[b[i]]++;total+=n;}}double h=0;for(double c:counts)if(c!=0){double p=(double)c/total;h-=p*Math.log(p)/Math.log(2);}return h;}
 public static void main(String[] args){try{if(args.length!=1)throw new IllegalArgumentException("Укажите путь к файлу");System.out.printf(java.util.Locale.US,"%.2f%n",entropy(Path.of(args[0])));}catch(NoSuchFileException e){System.out.println("Файл не найден: "+e.getFile());}catch(AccessDeniedException e){System.out.println("Нет доступа: "+e.getFile());}catch(IOException|IllegalArgumentException|SecurityException e){System.out.println("Ошибка: "+e.getMessage());}}
}

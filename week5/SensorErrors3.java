import java.util.Scanner;
class PacketException3 extends Exception { PacketException3(String s){super(s);} }
class FormatException3 extends Exception { FormatException3(String s){super(s);} }
class TemperatureException3 extends Exception { TemperatureException3(String s){super(s);} }
public class SensorErrors3 {
 static double[] calculate(String line)throws Exception{if(line.isEmpty()||line.length()>512)throw new PacketException3("Пустой или слишком длинный пакет");double[] sum=new double[100],count=new double[100];for(String p:line.split("@",-1)){if(!p.matches("[0-9]{2}-?[0-9]{1,2}"))throw new FormatException3("Неверный формат записи");int id=Integer.parseInt(p.substring(0,2)),t=Integer.parseInt(p.substring(2));if(t<-50||t>50)throw new TemperatureException3("Температура вне диапазона");sum[id]+=t;count[id]++;}for(int i=0;i<100;i++)sum[i]=count[i]==0?Double.NaN:sum[i]/count[i];return sum;}
 public static void main(String[] args){Scanner s=new Scanner(System.in);System.out.print("Пакет: ");String line=s.nextLine();System.out.print("Сортировка (1/2): ");String mode=s.nextLine();try{if(!mode.matches("[12]"))throw new IllegalArgumentException("Неверный режим");double[] a=calculate(line);int[] ids=new int[100];for(int i=0;i<100;i++)ids[i]=i;if(mode.equals("2"))for(int i=1;i<100;i++){int x=ids[i],j=i-1;while(j>=0&&Double.compare(a[ids[j]],a[x])>0){ids[j+1]=ids[j];j--;}ids[j+1]=x;}for(int i:ids)if(!Double.isNaN(a[i]))System.out.printf(java.util.Locale.US,"%02d %.1f%n",i,a[i]);}catch(Exception e){System.out.println(e.getClass().getSimpleName()+": "+e.getMessage());}}
}

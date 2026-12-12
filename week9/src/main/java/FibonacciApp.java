import java.util.*;
import java.io.File;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
public class FibonacciApp {
    @Getter @AllArgsConstructor
    public static class Measurement { private int n; private long plainNs,cachedNs,value; }
    static long plain(int n){if(n<0||n>40)throw new IllegalArgumentException("0..40");return n<2?n:plain(n-1)+plain(n-2);}
    static long cached(int n,Map<Integer,Long> m){if(n<0||n>92)throw new IllegalArgumentException("0..92");if(n<2)return n;Long v=m.get(n);if(v!=null)return v;long f=cached(n-1,m)+cached(n-2,m);m.put(n,f);return f;}
    static volatile long sink;
    public static void main(String[] args)throws Exception{
        int max=args.length==0?35:Integer.parseInt(args[0]);if(max<10||max>40)throw new IllegalArgumentException("10..40");
        for(int i=0;i<2000;i++){sink=plain(12);sink=cached(12,new HashMap<>());}
        List<Measurement> results=new ArrayList<>();XYSeries a=new XYSeries("Classic"),b=new XYSeries("Cached");
        for(int n=10;;n=Math.min(n+5,max)){long[]p=new long[5],c=new long[5];long v=0;
            for(int i=0;i<5;i++){long t=System.nanoTime();v=plain(n);p[i]=System.nanoTime()-t;t=System.nanoTime();long f=cached(n,new HashMap<>());c[i]=System.nanoTime()-t;if(f!=v)throw new AssertionError();sink=f;}
            Arrays.sort(p);Arrays.sort(c);Measurement m=new Measurement(n,p[2],c[2],v);results.add(m);a.add(n,m.getPlainNs());b.add(n,m.getCachedNs());
            System.out.printf("%d %d %d %d%n",m.getN(),m.getValue(),m.getPlainNs(),m.getCachedNs());if(n==max)break;}
        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(new File("measurements.json"),results);
        XYSeriesCollection data=new XYSeriesCollection();data.addSeries(a);data.addSeries(b);JFreeChart chart=ChartFactory.createXYLineChart("Fibonacci","n","Time (ns)",data);
        ChartUtils.saveChartAsPNG(new File("fibonacci.png"),chart,1000,600);
    }
}

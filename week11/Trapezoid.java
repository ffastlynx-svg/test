import java.util.function.DoubleUnaryOperator;
import java.util.Locale;

public class Trapezoid {
    static class Worker implements Runnable {
        final long from,to; final double a,h; final DoubleUnaryOperator f; double sum;
        Worker(long from,long to,double a,double h,DoubleUnaryOperator f){this.from=from;this.to=to;this.a=a;this.h=h;this.f=f;}
        public void run(){for(long i=from;i<to;i++){double x=a+i*h;sum+=(f.applyAsDouble(x)+f.applyAsDouble(x+h))*h/2;}}
    }
    public static double area(DoubleUnaryOperator f,double a,double b,long n,int count)throws InterruptedException{
        if(!Double.isFinite(a)||!Double.isFinite(b)||b<=a||n<1||count<1||count>256)throw new IllegalArgumentException("Invalid interval, steps or threads");
        int k=(int)Math.min(n,count); Worker[] w=new Worker[k]; Thread[] t=new Thread[k];double h=(b-a)/n;
        for(int i=0;i<k;i++){long start=(n/k)*i+Math.min(i,n%k),end=(n/k)*(i+1)+Math.min(i+1,n%k);w[i]=new Worker(start,end,a,h,f);t[i]=new Thread(w[i]);t[i].start();}
        double sum=0;for(int i=0;i<k;i++){t[i].join();sum+=w[i].sum;}return sum;
    }
    public static void main(String[]args)throws Exception{
        if(args.length!=4)throw new IllegalArgumentException("a b steps threads; function f(x)=x^2");
        double a=Double.parseDouble(args[0]),b=Double.parseDouble(args[1]);long n=Long.parseLong(args[2]);int threads=Integer.parseInt(args[3]);
        double value=area(x->x*x,a,b,n,threads);
        System.out.printf(Locale.US,"f(x)=x^2, a=%.2f, b=%.2f, n=%d, threads=%d%nArea=%.10f%nExact=%.10f%n",a,b,n,threads,value,(b*b*b-a*a*a)/3);
    }
}

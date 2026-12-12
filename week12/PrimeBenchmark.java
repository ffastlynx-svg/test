import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Logger;

public class PrimeBenchmark {
    private static final Logger LOG=Logger.getLogger(PrimeBenchmark.class.getName());
    // Basic trial division, as in the linked article. Exclude n itself.
    public static boolean isPrime(int n){if(n<2)return false;for(int i=2;i<n;i++)if(n%i==0)return false;return true;}
    static int count(int[] a,int lo,int hi){int c=0;for(int i=lo;i<hi;i++)if(isPrime(a[i]))c++;return c;}
    static class Task extends RecursiveTask<Integer>{
        final int[] a;final int lo,hi;
        Task(int[] a,int lo,int hi){this.a=a;this.lo=lo;this.hi=hi;}
        protected Integer compute(){if(hi-lo<=256)return count(a,lo,hi);int m=lo+(hi-lo)/2;Task left=new Task(a,lo,m);left.fork();int right=new Task(a,m,hi).compute();return left.join()+right;}
    }
    static int steal(int[] a,int k){ForkJoinPool pool=new ForkJoinPool(k);try{return pool.invoke(new Task(a,0,a.length));}finally{pool.shutdown();}}
    static int equal(int[] a,int k)throws Exception{ExecutorService pool=Executors.newFixedThreadPool(k);try{List<Future<Integer>> tasks=new ArrayList<>();for(int i=0;i<k;i++){int lo=(int)((long)a.length*i/k),hi=(int)((long)a.length*(i+1)/k);tasks.add(pool.submit(()->count(a,lo,hi)));}int s=0;for(Future<Integer> f:tasks)s+=f.get();return s;}finally{pool.shutdown();}}
    static int[] shuffle(int[] a){int[] b=a.clone();Random r=new Random(42);for(int i=b.length-1;i>0;i--){int j=r.nextInt(i+1),x=b[i];b[i]=b[j];b[j]=x;}return b;}
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("limit threads");int n=Integer.parseInt(args[0]),k=Integer.parseInt(args[1]);if(n<2||k<1||k>256)throw new IllegalArgumentException("Invalid arguments");
        int[] a=new int[n-1];for(int i=0;i<a.length;i++)a[i]=i+2;int[] b=shuffle(a);
        int expected=count(a,0,a.length);steal(a,k);equal(b,k);
        double[] ws=new double[3],eq=new double[3];int c=0,d=0;
        for(int i=0;i<3;i++){long t=System.nanoTime();if(i%2==0){c=steal(a,k);ws[i]=(System.nanoTime()-t)/1e6;t=System.nanoTime();d=equal(b,k);eq[i]=(System.nanoTime()-t)/1e6;}else{d=equal(b,k);eq[i]=(System.nanoTime()-t)/1e6;t=System.nanoTime();c=steal(a,k);ws[i]=(System.nanoTime()-t)/1e6;}if(c!=expected||d!=expected)throw new AssertionError();}
        Arrays.sort(ws);Arrays.sort(eq);LOG.info("limit="+n+", threads="+k+", primes="+expected);
        LOG.info(String.format(Locale.US,"Work stealing median ms=%.3f; shuffled static median ms=%.3f",ws[1],eq[1]));
        if(!isPrime(5)||!isPrime(7)||isPrime(1)||isPrime(25))throw new AssertionError("Prime checks");
    }
}

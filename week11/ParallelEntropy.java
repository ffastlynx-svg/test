import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.nio.ByteBuffer;
import java.util.Locale;
public class ParallelEntropy {
    static class Worker implements Runnable {
        final Path path;final long start,end; final long[] counts=new long[256]; IOException error;
        Worker(Path p,long a,long b){path=p;start=a;end=b;}
        public void run(){try(FileChannel ch=FileChannel.open(path,StandardOpenOption.READ)){
            byte[] data=new byte[1024*1024];ByteBuffer buf=ByteBuffer.wrap(data);ch.position(start);long left=end-start;
            while(left>0){buf.clear();buf.limit((int)Math.min(data.length,left));int n=ch.read(buf);if(n<0)throw new EOFException("File shortened");if(n==0)continue;for(int i=0;i<n;i++)counts[data[i]&255]++;left-=n;}
        }catch(IOException e){error=e;}}
    }
    public static double entropy(Path p,int count)throws Exception{
        if(count<1||count>256)throw new IllegalArgumentException("Invalid threads");long size=Files.size(p);if(size==0)return 0;
        int k=(int)Math.min(size,count);Worker[] w=new Worker[k];Thread[] t=new Thread[k];long[] total=new long[256];
        for(int i=0;i<k;i++){long a=size/k*i+Math.min(i,size%k),b=size/k*(i+1)+Math.min(i+1,size%k);w[i]=new Worker(p,a,b);t[i]=new Thread(w[i]);t[i].start();}
        for(int i=0;i<k;i++)t[i].join();
        for(Worker x:w){if(x.error!=null)throw x.error;for(int j=0;j<256;j++)total[j]+=x.counts[j];}
        double h=0;for(long c:total)if(c>0){double v=(double)c/size;h-=v*Math.log(v)/Math.log(2);}return h;
    }
    public static void main(String[]args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("file threads");Path p=Path.of(args[0]);int threads=Integer.parseInt(args[1]);long t=System.nanoTime();double h=entropy(p,threads);
        System.out.printf(Locale.US,"Bytes=%d, threads=%d, entropy=%.8f bits/byte, time=%.3f s%n",Files.size(p),threads,h,(System.nanoTime()-t)/1e9);
    }
}

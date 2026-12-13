import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

/** Socket-based master-worker analysis of the annual CSV entries in a shared ZIP. */
public class DistributedPrices {
    static final String VERSION = "ESTATE/1";
    static final int TIMEOUT = 240000;
    static final int CHUNK = 10000;

    static class Task {
        final int id;
        final String entry;
        final long size, crc;
        Task(int id, ZipEntry z) { this.id=id; entry=z.getName(); size=z.getSize(); crc=z.getCrc(); }
    }

    static class Peer implements Closeable {
        final Socket socket;
        final DataInputStream in;
        final DataOutputStream out;
        final String name;
        Peer(Socket socket) throws IOException {
            this.socket=socket;
            socket.setSoTimeout(TIMEOUT);
            in=new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            out=new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            if (!VERSION.equals(in.readUTF())) throw new IOException("Wrong protocol");
            name=in.readUTF();
            if (name.isBlank()) throw new IOException("Empty worker name");
        }
        public void close() throws IOException { socket.close(); }
    }

    static List<Task> tasks(Path archive) throws IOException {
        try (ZipFile zip=new ZipFile(archive.toFile())) {
            List<? extends ZipEntry> entries=Collections.list(zip.entries());
            entries.sort(Comparator.comparing(ZipEntry::getName));
            List<Task> result=new ArrayList<>();
            Set<String> names=new HashSet<>();
            for (ZipEntry z:entries) {
                if(z.isDirectory() || !z.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) continue;
                if(!names.add(z.getName())) throw new IOException("Duplicate ZIP entry");
                result.add(new Task(result.size()+1,z));
            }
            if(result.isEmpty()) throw new IOException("No CSV entries in ZIP");
            return result;
        }
    }

    static HousePrices.Batch readEntry(ZipFile zip, String entry, long size, long crc) throws IOException {
        ZipEntry z=zip.getEntry(entry);
        if(z==null || z.getSize()!=size || z.getCrc()!=crc)
            throw new IOException("Archive does not match master: "+entry);
        HousePrices.Batch result=new HousePrices.Batch();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(zip.getInputStream(z),StandardCharsets.UTF_8))) {
            String first=r.readLine();
            if(first==null) return result;
            HousePrices.Columns cols=new HousePrices.Columns(first);
            List<String> lines=new ArrayList<>(CHUNK);
            if(!cols.header) lines.add(first);
            String line;
            while((line=r.readLine())!=null) {
                lines.add(line);
                if(lines.size()==CHUNK) { HousePrices.merge(result,HousePrices.process(lines,cols)); lines.clear(); }
            }
            if(!lines.isEmpty()) HousePrices.merge(result,HousePrices.process(lines,cols));
        }
        return result;
    }

    static int groups(HousePrices.Batch b) {
        return b.data.values().stream().mapToInt(Map::size).sum();
    }

    static void sendResult(DataOutputStream out,int id,HousePrices.Batch b) throws IOException {
        out.writeUTF("RESULT");out.writeInt(id);
        out.writeLong(b.valid);out.writeLong(b.skipped);out.writeInt(groups(b));
        for(var year:b.data.entrySet()) for(var city:year.getValue().entrySet()) {
            out.writeInt(year.getKey());out.writeUTF(city.getKey());out.writeLong(city.getValue());
        }
        out.flush();
    }

    static HousePrices.Batch receive(Peer p,int id) throws IOException {
        String type=p.in.readUTF();int received=p.in.readInt();
        if(received!=id) throw new IOException("Wrong task ID");
        if(type.equals("ERROR")) throw new IOException(p.name+": "+p.in.readUTF());
        if(!type.equals("RESULT")) throw new IOException("Unexpected reply "+type);
        HousePrices.Batch b=new HousePrices.Batch();
        b.valid=p.in.readLong();b.skipped=p.in.readLong();int count=p.in.readInt();
        if(b.valid<0 || b.skipped<0 || count<0 || count>1000000 || count>b.valid)
            throw new IOException("Invalid result size");
        for(int i=0;i<count;i++) {
            int y=p.in.readInt();String c=p.in.readUTF();long price=p.in.readLong();
            if(y<1995 || y>2019 || c.isBlank() || price<=0) throw new IOException("Invalid result row");
            if(b.data.computeIfAbsent(y,k->new TreeMap<>()).put(c,price)!=null)
                throw new IOException("Duplicate group in reply");
        }
        return b;
    }

    static class WorkerResult {
        final HousePrices.Batch data=new HousePrices.Batch();
        final String name;
        int completed;
        WorkerResult(String name){this.name=name;}
    }

    static WorkerResult serve(Peer p,Task task,Queue<Task> pending) throws IOException {
        WorkerResult r=new WorkerResult(p.name);
        while(task!=null) {
            System.out.printf("ASSIGN worker=%s task=%d entry=%s%n",p.name,task.id,task.entry);
            p.out.writeUTF("TASK");p.out.writeInt(task.id);p.out.writeUTF(task.entry);
            p.out.writeLong(task.size);p.out.writeLong(task.crc);p.out.flush();
            HousePrices.Batch b=receive(p,task.id);
            HousePrices.merge(r.data,b);r.completed++;
            System.out.printf("RESULT worker=%s task=%d valid=%d skipped=%d groups=%d%n",
                p.name,task.id,b.valid,b.skipped,groups(b));
            task=pending.poll();
        }
        p.out.writeUTF("STOP");p.out.flush();
        return r;
    }

    static void master(int port,Path archive,Path output,int workers) throws Exception {
        if(workers<2 || workers>32) throw new IllegalArgumentException("Expected workers: 2..32");
        if(Files.exists(output)) throw new IOException("Output directory must not exist: "+output);
        List<Task> all=tasks(archive);
        Queue<Task> pending=new ConcurrentLinkedQueue<>(all);
        List<Peer> peers=new ArrayList<>();
        ExecutorService pool=Executors.newFixedThreadPool(workers);
        try(ServerSocket server=new ServerSocket(port)) {
            server.setSoTimeout(TIMEOUT);
            System.out.printf("LISTEN port=%d tasks=%d workers=%d%n",server.getLocalPort(),all.size(),workers);
            Set<String> names=new HashSet<>();
            for(int i=0;i<workers;i++) {
                Socket s=server.accept();
                try {
                    Peer p=new Peer(s);
                    if(!names.add(p.name)) throw new IOException("Duplicate worker name");
                    peers.add(p);
                    System.out.printf("CONNECTED worker=%s address=%s%n",p.name,s.getInetAddress().getHostAddress());
                } catch(IOException e) {s.close();throw e;}
            }
            long start=System.nanoTime();
            List<Future<WorkerResult>> futures=new ArrayList<>();
            CompletionService<WorkerResult> completion=new ExecutorCompletionService<>(pool);
            // Give each connected worker its first task before starting any handler.
            List<Task> initial=new ArrayList<>();
            for(Peer p:peers) initial.add(pending.poll());
            for(int i=0;i<peers.size();i++) {
                Peer p=peers.get(i);Task first=initial.get(i);
                futures.add(completion.submit(()->serve(p,first,pending)));
            }
            HousePrices.Batch total=new HousePrices.Batch();
            int done=0;Map<String,Integer> stats=new TreeMap<>();
            for(int i=0;i<workers;i++) {
                WorkerResult r=completion.take().get();
                HousePrices.merge(total,r.data);done+=r.completed;stats.put(r.name,r.completed);
            }
            if(done!=all.size() || total.valid==0) throw new IOException("Incomplete or empty result");
            HousePrices.charts(total,output);HousePrices.cityCharts(total,output);
            List<String> summary=new ArrayList<>();
            stats.forEach((name,n)->summary.add("WORKER "+name+" tasks="+n));
            summary.add(String.format(Locale.ROOT,"SUMMARY tasks=%d valid=%d skipped=%d years=%d groups=%d elapsed_s=%.3f",
                    done,total.valid,total.skipped,total.data.size(),groups(total),(System.nanoTime()-start)/1e9));
            Files.write(output.resolve("summary.txt"),summary,StandardCharsets.UTF_8);
            summary.forEach(System.out::println);
        } finally {
            for(Peer p:peers) try {p.close();}catch(IOException ignored){}
            pool.shutdownNow();
        }
    }

    static Socket connect(String host,int port) throws Exception {
        long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(120);
        IOException last=null;
        do {
            Socket s=new Socket();
            try {s.connect(new InetSocketAddress(host,port),2000);s.setSoTimeout(TIMEOUT);return s;}
            catch(IOException e){last=e;s.close();Thread.sleep(500);}
        }while(System.nanoTime()<until);
        throw new IOException("Master unavailable",last);
    }

    static void worker(String host,int port,Path archive,String name) throws Exception {
        try(ZipFile zip=new ZipFile(archive.toFile());Socket socket=connect(host,port);
            DataInputStream in=new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            DataOutputStream out=new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {
            out.writeUTF(VERSION);out.writeUTF(name);out.flush();
            System.out.printf("READY worker=%s host=%s pid=%d%n",name,InetAddress.getLocalHost().getHostName(),ProcessHandle.current().pid());
            for(;;) {
                String command=in.readUTF();
                if(command.equals("STOP")) break;
                if(!command.equals("TASK")) throw new IOException("Unexpected command");
                int id=in.readInt();String entry=in.readUTF();long size=in.readLong(),crc=in.readLong();
                try {
                    HousePrices.Batch b=readEntry(zip,entry,size,crc);
                    sendResult(out,id,b);
                    System.out.printf("DONE worker=%s task=%d valid=%d skipped=%d%n",name,id,b.valid,b.skipped);
                }catch(Exception e){
                    out.writeUTF("ERROR");out.writeInt(id);out.writeUTF(e.toString());out.flush();throw e;
                }
            }
            System.out.println("STOP "+name);
        }
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=5) throw new IllegalArgumentException(
            "master port archive.zip output workers | worker host port archive.zip name");
        switch(args[0]) {
            case "master": master(Integer.parseInt(args[1]),Path.of(args[2]),Path.of(args[3]),Integer.parseInt(args[4]));break;
            case "worker": worker(args[1],Integer.parseInt(args[2]),Path.of(args[3]),args[4]);break;
            default: throw new IllegalArgumentException("master or worker");
        }
    }
}

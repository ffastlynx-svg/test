import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Logger;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class HousePrices {
    static final Logger LOG=Logger.getLogger(HousePrices.class.getName());
    static List<String> csv(String line){
        List<String> a=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;
        for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(q&&i+1<line.length()&&line.charAt(i+1)=='"'){b.append('"');i++;}else q=!q;}else if(c==','&&!q){a.add(b.toString());b.setLength(0);}else b.append(c);}
        if(q)throw new IllegalArgumentException("Unclosed CSV quote");a.add(b.toString());return a;
    }
    static class Columns {int price=1,date=2,city=11;boolean header=false;
        Columns(String first){List<String> a=csv(first);for(int i=0;i<a.size();i++){String v=a.get(i).replace("\uFEFF","").toLowerCase(Locale.ROOT).replaceAll("[^a-z]","");if(v.equals("price")||v.equals("pricepaid")){price=i;header=true;}else if(v.equals("date")||v.equals("dateoftransfer")||v.equals("transferdate")||v.equals("transactiondate"))date=i;else if(v.equals("towncity")||v.equals("city")||v.equals("town"))city=i;}}
    }
    static class Batch {Map<Integer,Map<String,Long>> data=new TreeMap<>();long valid,skipped;}
    static Batch process(List<String> lines,Columns cols){Batch b=new Batch();for(String line:lines){try{List<String> a=csv(line);long price=Long.parseLong(a.get(cols.price).trim());String city=a.get(cols.city).trim().toUpperCase(Locale.ROOT);String date=a.get(cols.date).trim();int year=Integer.parseInt(date.substring(0,4));if(price<=0||city.isEmpty()||year<1995||year>2019){b.skipped++;continue;}b.data.computeIfAbsent(year,k->new TreeMap<>()).merge(city,price,Math::max);b.valid++;}catch(RuntimeException e){b.skipped++;}}return b;}
    static void merge(Batch all,Batch b){all.valid+=b.valid;all.skipped+=b.skipped;b.data.forEach((y,m)->m.forEach((city,p)->all.data.computeIfAbsent(y,k->new TreeMap<>()).merge(city,p,Math::max)));}
    static Batch analyse(Path file,int threads)throws Exception{
        if(threads<1||threads>64)throw new IllegalArgumentException("threads 1..64");ExecutorService pool=Executors.newFixedThreadPool(threads);Batch all=new Batch();Deque<Future<Batch>> queue=new ArrayDeque<>();
        try(BufferedReader r=Files.newBufferedReader(file,StandardCharsets.UTF_8)){String first=r.readLine();if(first==null)return all;Columns cols=new Columns(first);List<String> chunk=new ArrayList<>();if(!cols.header)chunk.add(first);String line;while((line=r.readLine())!=null){chunk.add(line);if(chunk.size()==10000){List<String> ready=chunk;queue.add(pool.submit(()->process(ready,cols)));chunk=new ArrayList<>();if(queue.size()>=2*threads)merge(all,queue.remove().get());}}if(!chunk.isEmpty()){List<String> ready=chunk;queue.add(pool.submit(()->process(ready,cols)));}while(!queue.isEmpty())merge(all,queue.remove().get());}finally{pool.shutdownNow();}return all;
    }
    static void charts(Batch b,Path out)throws IOException{
        Files.createDirectories(out);
        try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(out.resolve("max_prices.csv")))){w.println("year,city,max_price_gbp");for(var e:b.data.entrySet())for(var c:e.getValue().entrySet())w.printf("%d,\"%s\",%d%n",e.getKey(),c.getKey().replace("\"","\"\""),c.getValue());}
        for(var e:b.data.entrySet()){
            List<Map.Entry<String,Long>> top=new ArrayList<>(e.getValue().entrySet());top.sort(Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));if(top.size()>10)top=top.subList(0,10);
            BufferedImage img=new BufferedImage(1100,100+45*top.size(),BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,img.getWidth(),img.getHeight());g.setColor(Color.BLACK);g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString("Maximum sale prices (GBP), "+e.getKey(),20,32);g.setFont(new Font("SansSerif",Font.PLAIN,16));long max=top.get(0).getValue();int y=60;for(var c:top){g.setColor(Color.BLACK);g.drawString(c.getKey().length()>29?c.getKey().substring(0,26)+"...":c.getKey(),20,y+20);g.setColor(new Color(80,125,175));g.fillRect(300,y,(int)(580.0*c.getValue()/max),28);g.setColor(Color.BLACK);g.drawString(String.format(Locale.US,"%,d",c.getValue()),890,y+20);y+=45;}g.dispose();ImageIO.write(img,"png",out.resolve("year-"+e.getKey()+".png").toFile());
        }
    }
    static void cityCharts(Batch b,Path out)throws IOException{
        Map<String,Long> global=new TreeMap<>();b.data.values().forEach(m->m.forEach((c,p)->global.merge(c,p,Math::max)));
        List<String> cities=new ArrayList<>(global.keySet());cities.sort(Comparator.<String>comparingLong(global::get).reversed().thenComparing(Comparator.naturalOrder()));
        for(int i=0;i<Math.min(10,cities.size());i++){String city=cities.get(i);long max=global.get(city);
            BufferedImage img=new BufferedImage(1200,650,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,1200,650);g.setColor(Color.BLACK);g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString(city+" - maximum annual prices (GBP)",40,38);
            g.setFont(new Font("SansSerif",Font.PLAIN,14));int base=555;g.drawLine(65,base,1165,base);int x=75;for(int year=1995;year<=2019;year++){Long value=b.data.getOrDefault(year,Collections.emptyMap()).get(city);if(value!=null){int h=(int)(450.0*value/max);g.setColor(new Color(80,125,175));g.fillRect(x,base-h,34,h);g.setColor(Color.BLACK);if(year%5==0||year==2019)g.drawString(String.format(Locale.US,"%.1fm",value/1e6),x-5,base-h-5);}g.setColor(Color.BLACK);g.drawString(Integer.toString(year),x,base+22+(year%2)*18);x+=43;}g.drawString("Missing year: no bar; maximum scale: "+String.format(Locale.US,"%,d",max)+" GBP",70,625);g.dispose();ImageIO.write(img,"png",out.resolve(String.format(Locale.ROOT,"city-%02d.png",i+1)).toFile());}
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("input.csv or directory; outputDir threads");Path input=Path.of(args[0]);int threads=Integer.parseInt(args[2]);Batch b=new Batch();if(Files.isDirectory(input)){List<Path> files;try(var stream=Files.walk(input)){files=stream.filter(Files::isRegularFile).filter(x->x.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")).sorted().collect(java.util.stream.Collectors.toList());}for(Path file:files){Batch part=analyse(file,threads);merge(b,part);LOG.info(file.getFileName()+": valid="+part.valid+", skipped="+part.skipped);}}else b=analyse(input,threads);if(b.valid==0)throw new IllegalArgumentException("No valid data; check CSV format");charts(b,Path.of(args[1]));cityCharts(b,Path.of(args[1]));LOG.info("valid="+b.valid+", skipped="+b.skipped+", years="+b.data.size()+", city-year groups="+b.data.values().stream().mapToInt(Map::size).sum());for(var e:b.data.entrySet()){var m=Collections.max(e.getValue().entrySet(),Map.Entry.comparingByValue());LOG.info(e.getKey()+": "+m.getKey()+" "+m.getValue());}
    }
}

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
public class ChatClient {
    public static void main(String[]args)throws Exception{
        if(args.length!=3)throw new IllegalArgumentException("host port name");
        try(Socket s=new Socket(args[0],Integer.parseInt(args[1]));BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8));PrintWriter out=new PrintWriter(new OutputStreamWriter(s.getOutputStream(),StandardCharsets.UTF_8),true);BufferedReader console=new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8))){
            out.println(args[2]);
            Thread reader=new Thread(()->{try{String line;while((line=in.readLine())!=null)System.out.println(line);}catch(IOException e){System.err.println("Disconnected");}});
            reader.start();String line;while((line=console.readLine())!=null){out.println(line);if(line.equals("/quit"))break;}s.shutdownOutput();reader.join();
        }
    }
}

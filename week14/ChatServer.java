import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private final Set<Client> clients=ConcurrentHashMap.newKeySet();
    private synchronized void broadcast(String message){System.out.println(message);for(Client c:clients)c.send(message);}
    private class Client implements Runnable{
        final Socket socket;PrintWriter out;String name;
        Client(Socket socket){this.socket=socket;}
        synchronized void send(String s){if(out!=null)out.println(s);}
        public void run(){try(Socket s=socket;BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8));PrintWriter writer=new PrintWriter(new OutputStreamWriter(s.getOutputStream(),StandardCharsets.UTF_8),true)){
            out=writer;String first=in.readLine();if(first==null||first.trim().isEmpty()){send("Name required");return;}name=first.trim();clients.add(this);broadcast(name+" joined");String line;while((line=in.readLine())!=null&&!line.equals("/quit")){if(line.equals("/users"))send("Online: "+clients.size());else broadcast(name+": "+line);}
        }catch(IOException e){System.err.println("Connection closed: "+e.getMessage());}finally{if(clients.remove(this))broadcast(name+" left");}}
    }
    public void serve(int port)throws IOException{try(ServerSocket server=new ServerSocket(port)){System.out.println("Server listening on "+server.getLocalPort());while(true){Socket s=server.accept();new Thread(new Client(s)).start();}}}
    public static void main(String[]args)throws IOException{new ChatServer().serve(args.length==0?5000:Integer.parseInt(args[0]));}
}

package messenger.client;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    static void main(String[] args){
        try {
            Socket socket = new Socket("localhost", 5000);
            System.out.println("Connected to localhost:5000");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Thread listener = new Thread(new ServerListener(in));
            listener.start();

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in));
            String line;
            while((line = keyboard.readLine()) != null){
                out.println(line);
                if(line.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
            socket.close();

        }catch(IOException e) {
            System.out.println("Cannot connect to localhost:5000. Is the server running?");
        }
    }
}

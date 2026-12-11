package messenger.client;
import java.io.BufferedReader;
import java.io.IOException;

public class ServerListener implements Runnable {
    private BufferedReader in;
    public ServerListener(BufferedReader in) {
        this.in = in;
    }
    @Override
    public void run(){
        try {
            String line;
            while(true) {
                line = in.readLine();
                if(line != null) System.out.println(line);
                else break;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Disconnected from server.");

    }
}

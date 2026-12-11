package messenger.server;
import messenger.db.Database;
import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private int port;
    private Database db;
    private ServerSocket serverSocket;
    private boolean running = true;

    public ChatServer(int port, Database db){
        this.port = port;
        this.db = db;
    }
    public void start() throws IOException {
        MessageDao messages = new MessageDao(db);
        UserDao users = new UserDao(db);
        RoomDao rooms = new RoomDao(db);
        ChatService chat = new ChatService();
        serverSocket = new ServerSocket(port);
        System.out.println("Server started on port " + port);
        while(running){
            try{
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, chat, users,
                        rooms, messages);
                Thread thread = new Thread(clientHandler);
                thread.start();
            } catch (IOException e){
                //
            }
        }
    }
    public void stop() throws IOException{
        running = false;
        if (serverSocket != null) {
            serverSocket.close();
        }
    }
    public static void main(String[] args) {
        try{
            Database db = new Database("jdbc:mysql://localhost:3306/messenger", "root", "andria2k10");
            ChatServer server = new ChatServer(5000, db);
            server.start();
        } catch (IOException e){
            System.out.println("Could not start the server");
        }
    }
}

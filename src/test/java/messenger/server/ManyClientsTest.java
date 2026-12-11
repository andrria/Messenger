package messenger.server;
import messenger.db.Database;
import messenger.db.MessageDao;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ManyClientsTest {
    private final String url = "jdbc:mysql://localhost:3306/messenger_test";
    private final String user = "root";
    private final String password = "andria2k10";


    @Test
    void tenClientsSendMessagesAtTheSameTime() throws Exception {
        Database db = new Database(url, user, password);
        clearDatabase(db);
        ChatServer server = new ChatServer(5555, db);
        Thread serverThread = new Thread(() -> {
            try{
                server.start();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(500);
        List<Socket> sockets = new ArrayList<>();
        List<PrintWriter> outputs = new ArrayList<>();
        List<BufferedReader> inputs = new ArrayList<>();
        List<Integer> receivedMessages = new ArrayList<>();
        try {
            for(int i = 0; i < 10; i++) {
                try(Socket socket = new Socket("localhost", 5555);
                     BufferedReader input = new BufferedReader(new InputStreamReader
                             (socket.getInputStream()));
                     PrintWriter output = new PrintWriter(socket.getOutputStream(),
                             true)) {

                    output.println("REGISTER andria" + i + 1 + " password" + i + 1);
                    assertEquals("OK Registered. Please log in.", input.readLine());
                }
            }
            for(int i = 0; i < 10; i++) {
                Socket socket = new Socket("localhost", 5555);
                sockets.add(socket);
                inputs.add(new BufferedReader(new InputStreamReader
                        (socket.getInputStream())));
                outputs.add(new PrintWriter(socket.getOutputStream(), true));
                outputs.get(i).println("LOGIN andria" + i + 1 + " password" + i + 1);
                assertTrue(inputs.get(i).readLine().startsWith("OK Welcome"));
                receivedMessages.add(0);
            }

            for (int i = 0; i < 10; i++) {
                final int index = i;
                Thread listener = new Thread(() -> {
                    try {
                        String line;
                        while ((line = inputs.get(index).readLine()) != null){
                            if (line.startsWith("MSG ")) {
                                synchronized (receivedMessages) {
                                    receivedMessages.set(index,
                                            receivedMessages.get(index) + 1);
                                    receivedMessages.notifyAll();
                                }
                            }
                        }
                    } catch (IOException e) {
                        System.out.println(e.getMessage());
                    }
                });
                listener.setDaemon(true);
                listener.start();
            }
            List<Thread> sendingThreads = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                final int index = i;
                Thread thread = new Thread(() -> {
                    for (int j = 1; j <= 100; j++) {
                        outputs.get(index).println(
                                "MSG message-" + index + "-" + j);
                    }
                });
                sendingThreads.add(thread);
                thread.start();
            }
            for (Thread thread : sendingThreads) {
                thread.join();
            }
            long endTime = System.currentTimeMillis() + 10000;
            synchronized (receivedMessages){
                while (true){
                    boolean allReceived = true;
                    for (int count : receivedMessages) {
                        if (count != 1000) {
                            allReceived = false;
                            break;
                        }
                    }
                    if(allReceived) {
                        break;
                    }
                    long remaining = endTime - System.currentTimeMillis();
                    if (remaining <= 0) {
                        break;
                    }
                    receivedMessages.wait(remaining);
                }
            }
            for(int count : receivedMessages) {
                assertEquals(1000, count);
            }
            MessageDao messages = new MessageDao(db);
            System.out.println("Database messages: " + messages.count());
            assertEquals(1000, messages.count());

        }finally {
            for(Socket socket : sockets) {
                socket.close();
            }
            server.stop();
        }
    }

    private void clearDatabase(Database db) throws Exception {
        try(Connection connection = db.getConnection();
             Statement statement = connection.createStatement()){

            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms");
        }
    }
}

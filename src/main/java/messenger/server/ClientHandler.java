package messenger.server;
import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;
import messenger.exception.InvalidCommandException;
import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.util.List;

public class ClientHandler implements Runnable, Recipient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ChatService chat;
    private UserDao users;
    private RoomDao rooms;
    private MessageDao messages;
    private User user;
    private Room currentRoom;
    private CommandParser parser = new CommandParser();
    private boolean running = true;
    public ClientHandler(Socket socket, ChatService chat, UserDao users, RoomDao rooms,
                         MessageDao messages) throws IOException {
        this.socket = socket;
        this.chat = chat;
        this.users = users;
        this.rooms = rooms;
        this.messages = messages;
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }
    @Override
    public void run() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Command command = parser.parse(line);
                    String name = command.getName();
                    if (user == null && !name.equals("REGISTER") && !name.equals("LOGIN") && !name.equals("QUIT")) {
                        send("ERROR Please log in first");
                        continue;
                    }
                    switch (name){
                        case "REGISTER":
                            handleRegister(command);
                            break;

                        case "LOGIN":
                            handleLogin(command);
                            break;

                        case "MSG":
                            handleMsg(command);
                            break;

                        case "HISTORY":
                            handleHistory();
                            break;

                        case "USERS":
                            handleUsers();
                            break;

                        case "QUIT":
                            handleQuit();
                            break;
                        case "JOIN":
                            handleJoin(command);
                            break;
                        case "ROOMS":
                            handleRooms();
                            break;
                        case "W":
                            handleWhisper(command);
                            break;
                        default:
                            break;
                    }
                } catch (InvalidCommandException e) {
                    send("ERROR " + e.getMessage());
                } catch (SQLException e) {
                    send("ERROR Database error");
                    System.out.println(e.getMessage());
                }
            }
        } catch (IOException e) {
            //
        }
        finally {
            logout();
            try {
                socket.close();
            } catch (IOException e) {
                //
            }
        }
    }

    @Override
    public synchronized void send(String line) {
        out.println(line);
    }

    @Override
    public String getUsername() {
        if (user != null){
            return user.getUsername();
        } else return null;

    }

    @Override
    public String getCurrentRoom() {
        if (currentRoom != null) {
            return currentRoom.getName();
        } else return null;
    }

    private void handleRegister(Command command) throws SQLException{
        if(user != null) {
            send("ERROR You are already logged in");
            return;
        }
        String username = command.getArg(0);
        String password = command.getArg(1);

        if(!username.matches("[A-Za-z0-9_]{3,30}")) {
            send("ERROR Username must be length of 3-30, be letters, digits or _");
            return;
        }
        if(password.length() < 7) {
            send("ERROR Password must be at least 7 characters");
            return;
        }
        if(!password.matches(".*\\d.*")) {
            send("ERROR Password must contain at least one number");
            return;
        }
        try{
            users.register(username, password);
            send("OK Registered. Please log in.");
        } catch (UsernameTakenException e) {
            send("ERROR " + e.getMessage());
        }
    }

    private void handleLogin(Command command) throws SQLException {
        if (user != null) {
            send("ERROR You are already logged in");
            return;
        }
        String username = command.getArg(0);
        String password = command.getArg(1);
        User foundUser = users.checkLogin(username, password);
        if (foundUser == null) {
            send("ERROR Wrong username or password");
            return;
        }
        Room general = rooms.findOrCreate("general");
        user = foundUser;
        currentRoom = general;
        if (chat.addOnline(this) == false) {
            user = null;
            currentRoom = null;
            send("ERROR " + username + " is already logged in");
            return;
        }

        int onlineCount = chat.countInRoom("general");
        send("OK Welcome " + username + "! You are in general. " + onlineCount + " online here.");
        chat.broadcastToRoom("general", "INFO " + username + " joined general", username);

        List<Message> history = messages.findLastInRoom(currentRoom.getId(), 20);
        if (history.isEmpty()) {
            send("INFO No messages yet");

        }else{
            for (Message message : history) {
                send("MSG " + message.format());
            }
        }
    }

    private void handleMsg(Command command) throws SQLException {
        String messageText = command.getArg(0);
        if (messageText.length() > 500) {
            send("ERROR Message is too long (max 500)");
            return;
        }
        Message message = messages.saveRoomMessage(user.getId(), currentRoom.getId(), messageText);
        chat.broadcastToRoom(currentRoom.getName(),
                "MSG " + message.format(), null);
    }
    private void handleHistory() throws SQLException {
        List<Message> history = messages.findLastInRoom(currentRoom.getId(), 20);
        if (history.isEmpty()) {
            send("INFO No messages yet");

        }else{
            for (Message message : history) {
                send("MSG " + message.format());
            }
        }
    }
    private void handleUsers() {
        List<String> onlineUsers = chat.onlineUsers();
        if (onlineUsers.isEmpty()) {
            send("OK Online: ");
        } else {
            String online = "";
            for(int i = 0; i<onlineUsers.size(); i++) {
                online += onlineUsers.get(i);
                if(i < onlineUsers.size() - 1){
                    online += ", ";
                }
            }
            send("OK Online: " + online);
        }
    }
    private void handleJoin(Command command) throws SQLException {
        String roomName = command.getArg(0).toLowerCase();
        if (!roomName.matches("[A-Za-z0-9-]{2,30}")) {
            send("ERROR Room name must be length of 3-30, be letters, digits or -");
            return;
        }
        if (currentRoom.getName().equals(roomName)) {
            send("ERROR You are already in " + roomName);
            return;
        }
        Room newRoom = rooms.findOrCreate(roomName);

        chat.broadcastToRoom(currentRoom.getName(),
                "INFO " + user.getUsername() + " left " + currentRoom.getName(), user.getUsername());

        currentRoom = newRoom;
        send("OK You are now in " + roomName);
        List<Message> history = messages.findLastInRoom(currentRoom.getId(), 20);
        for(Message message : history) {
            send("MSG " + message.format());
        }
        chat.broadcastToRoom(roomName,
                "INFO " + user.getUsername() + " joined " + roomName, user.getUsername());
    }
    private void handleRooms() throws SQLException {
        List<Room> Rooms = rooms.findAll();
        String roomNames = "";
        for(int i = 0; i<Rooms.size(); i++) {
            roomNames += Rooms.get(i).getName();
            if(i < Rooms.size()-1){
                roomNames+= ", ";
            }
        }
        send("OK Rooms: " + roomNames);
    }
    private void handleWhisper(Command command) throws SQLException {
        String receiverName = command.getArg(0);
        String message = command.getArg(1);
        if (receiverName.equalsIgnoreCase(user.getUsername())) {
            send("ERROR You cannot message yourself");
            return;
        }
        User receiver = users.findByUsername(receiverName);
        if(receiver == null) {
            send("ERROR User " + receiverName + " not found");
            return;
        }
        if(!chat.isOnline(receiverName)){
            send("ERROR " + receiverName + " is not online");
            return;
        }
        if(message.length() > 500) {
            send("ERROR Message is too long (max 500)");
            return;
        }
        Message message1 = messages.savePrivateMessage(user.getId(), receiver.getId(),
                message);
        chat.sendPrivate(receiverName, "PRIVATE " + message1.format());
        send("OK Sent to " + receiverName);
    }
    private void handleQuit() {
        send("OK Bye!");
        logout();
        running = false;
    }
    private void logout() {
        if(user != null) {
            String username = user.getUsername();
            String roomName = currentRoom.getName();
            chat.broadcastToRoom(roomName, "INFO " + username + " left " + roomName, username);
            chat.removeOnline(username);
            user = null;
            currentRoom = null;
        }
    }
}

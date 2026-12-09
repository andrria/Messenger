package messenger.server;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatService {
    private Map<String, Recipient> online = new HashMap<>();
    public synchronized boolean addOnline(Recipient recipient) {
        if (online.containsKey(recipient.getUsername())) {
            return false;
        }
        online.put(recipient.getUsername(), recipient);
        return true;
    }
    public synchronized void removeOnline(String username) {
        online.remove(username);
    }
    public synchronized boolean isOnline(String username) {
        return online.containsKey(username);
    }
    public synchronized void broadcastToRoom(String room, String line, String exceptUsername){
        for (Recipient recipient : online.values()) {
            if (recipient.getCurrentRoom().equals(room) && !recipient.getUsername().equals(exceptUsername)) {
                recipient.send(line);
            }
        }
    }
    public synchronized boolean sendPrivate(String toUsername, String line) {
        Recipient recipient = online.get(toUsername);
        if (recipient != null) {
            recipient.send(line);
            return true;
        } else return false;

    }
    public synchronized int countInRoom(String room) {
        int count=0;
        for(Recipient recipient : online.values()) {
            if (recipient.getCurrentRoom().equals(room)){
                count++;
            }
        }
        return count;
    }
    public synchronized List<String> onlineUsers() {
        List<String> usernames = new ArrayList<>();
        for (Recipient recipient : online.values()) {
            usernames.add(recipient.getUsername() + " (" + recipient.getCurrentRoom() + ")");
        }
        Collections.sort(usernames);
        return usernames;
    }
}

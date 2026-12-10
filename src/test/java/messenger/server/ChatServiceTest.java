package messenger.server;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ChatServiceTest {
    private class FakeRecipient implements Recipient {
        private String username;
        private String room;
        private List<String> receivedMessages = new ArrayList<>();
        public FakeRecipient(String username, String room) {
            this.username = username;
            this.room = room;
        }
        @Override
        public String getUsername() {
            return username;
        }
        @Override
        public String getCurrentRoom() {
            return room;
        }
        @Override
        public void send(String line) {
            receivedMessages.add(line);
        }
    }
    @Test
    public void testAddOnlineTwice() {
        ChatService chat = new ChatService();
        FakeRecipient first = new FakeRecipient("andria", "general");
        FakeRecipient second = new FakeRecipient("andria", "general");

        assertTrue(chat.addOnline(first));
        assertFalse(chat.addOnline(second));
    }

    @Test
    public void testBroadcastToRoom() {
        ChatService chat = new ChatService();
        FakeRecipient andria = new FakeRecipient("andria", "general");
        FakeRecipient saba = new FakeRecipient("saba", "general");
        FakeRecipient gio = new FakeRecipient("gio", "games");
        chat.addOnline(andria);
        chat.addOnline(saba);
        chat.addOnline(gio);
        chat.broadcastToRoom("general", "Hello!", null);

        assertTrue(gio.receivedMessages.isEmpty());
        assertEquals(1, andria.receivedMessages.size());
        assertEquals(1, saba.receivedMessages.size());
    }

    @Test
    public void testBroadcastSkipsUsername() {
        ChatService chat = new ChatService();
        FakeRecipient andria = new FakeRecipient("andria", "general");
        FakeRecipient saba = new FakeRecipient("saba", "general");
        chat.addOnline(andria);
        chat.addOnline(saba);
        chat.broadcastToRoom("general", "Hello!", "andria");

        assertTrue(andria.receivedMessages.isEmpty());
        assertEquals(1, saba.receivedMessages.size());
    }
    @Test
    public void testSendPrivateToOfflineUser() {
        ChatService chat = new ChatService();
        assertFalse(chat.sendPrivate("saba", "Hello!"));
    }
    @Test
    public void testOnlineUsersSorted() {
        ChatService chat = new ChatService();
        chat.addOnline(new FakeRecipient("saba", "general"));
        chat.addOnline(new FakeRecipient("andria", "games"));
        chat.addOnline(new FakeRecipient("gio", "general"));
        List<String> onlineUsers = chat.onlineUsers();

        assertEquals("andria (games)", onlineUsers.get(0));
        assertEquals("gio (general)", onlineUsers.get(1));
        assertEquals("saba (general)", onlineUsers.get(2));
    }
    @Test
    public void testChangingReturnedListDoesNotChangeService() {
        ChatService chat = new ChatService();
        chat.addOnline(new FakeRecipient("andria", "general"));
        List<String> onlineUsers = chat.onlineUsers();
        onlineUsers.clear();

        assertEquals(1, chat.onlineUsers().size());
        assertEquals("andria (general)", chat.onlineUsers().get(0));
    }
    @Test
    public void testRemoveOnline() {
        ChatService chat = new ChatService();
        FakeRecipient andria = new FakeRecipient("andria", "general");
        chat.addOnline(andria);

        assertTrue(chat.isOnline("andria"));
        chat.removeOnline("andria");
        assertFalse(chat.isOnline("andria"));
    }
}

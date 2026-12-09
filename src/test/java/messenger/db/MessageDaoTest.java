package messenger.db;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class MessageDaoTest {
    private Database db;
    private UserDao userDao;
    private RoomDao roomDao;
    private MessageDao messageDao;
    private User sender;
    private User receiver;
    private Room generalRoom;
    private Room gamesRoom;
    @BeforeEach
    public void setUp() throws Exception {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root",
                "andria2k10");
        userDao = new UserDao(db);
        roomDao = new RoomDao(db);
        messageDao = new MessageDao(db);

        try (Connection connection = db.getConnection();
             Statement statement = connection.createStatement()){
            statement.execute("DELETE FROM messages");
            statement.execute("DELETE FROM users");
            statement.execute("DELETE FROM rooms WHERE name <> 'general'");
        }
        sender = userDao.register("andria", "1234");
        receiver = userDao.register("saba", "5678");
        generalRoom = roomDao.findOrCreate("general");
        gamesRoom = roomDao.findOrCreate("games");
    }

    @Test
    public void testSaveRoomMessage() throws Exception {
        Message message = messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(),
                "Hello everyone");
        assertNotNull(message);
        assertTrue(message.getId() > 0);
        assertEquals(sender.getId(), message.getSenderId());
        assertEquals("andria", message.getSenderName());
        assertEquals(generalRoom.getId(), message.getRoomId());
        assertNull(message.getReceiverId());
        assertEquals("Hello everyone", message.getText());
        assertNotNull(message.getSentAt());
        assertFalse(message.isPrivate());
    }

    @Test
    public void testSavePrivateMessage() throws Exception {
        Message message = messageDao.savePrivateMessage(
                sender.getId(), receiver.getId(), "Hello saba"
        );

        assertNotNull(message);
        assertTrue(message.getId() > 0);
        assertEquals(sender.getId(), message.getSenderId());
        assertEquals("andria", message.getSenderName());
        assertNull(message.getRoomId());
        assertEquals(receiver.getId(), message.getReceiverId());
        assertEquals("Hello saba", message.getText());
        assertNotNull(message.getSentAt());
        assertTrue(message.isPrivate());
    }
    @Test
    public void testFindById() throws Exception {
        Message savedMessage = messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(),
                "Hello");
        Message foundMessage = messageDao.findById(savedMessage.getId());

        assertNotNull(foundMessage);
        assertEquals(savedMessage.getId(), foundMessage.getId());
        assertEquals("andria", foundMessage.getSenderName());
        assertEquals("Hello", foundMessage.getText());
    }

    @Test
    public void testFindLastInRoom() throws Exception {
        for(int i=1; i<=25; i++) {
            messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(),
                    "Message " + i);
        }

        List<Message> messages = messageDao.findLastInRoom(generalRoom.getId(), 20);
        assertEquals(20, messages.size());
        assertEquals("Message 6", messages.get(0).getText());
        assertEquals("Message 25", messages.get(19).getText());
    }

    @Test
    public void testFindLastInRoomExcludesOtherRooms() throws Exception {
        messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(),
                "General message");
        messageDao.saveRoomMessage(sender.getId(), gamesRoom.getId(),
                "Games message"
        );
        List<Message> messages = messageDao.findLastInRoom(generalRoom.getId(), 20);
        assertEquals(1, messages.size());
        assertEquals("General message", messages.get(0).getText());
        assertEquals(generalRoom.getId(), messages.get(0).getRoomId());
    }

    @Test
    public void testCount() throws Exception {
        messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(), "First message");
        messageDao.saveRoomMessage(sender.getId(), generalRoom.getId(), "Second message");
        assertEquals(2, messageDao.count());
    }

    @Test
    public void testFindByIdNotFound() throws Exception {
        Message message = messageDao.findById(-1);
        assertNull(message);
    }
}

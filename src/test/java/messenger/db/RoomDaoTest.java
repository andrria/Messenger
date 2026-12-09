package messenger.db;
import messenger.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RoomDaoTest {
    private Database db;
    private RoomDao roomDao;
    @BeforeEach
    public void setUp() throws Exception {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root",
                "andria2k10");
        roomDao = new RoomDao(db);
        try (Connection connection = db.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DELETE FROM messages");
            statement.execute("DELETE FROM users");
            statement.execute("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    public void testFindGeneralRoom() throws Exception {
        Room room = roomDao.findByName("general");
        assertNotNull(room);
        assertTrue(room.getId() > 0);
        assertEquals("general", room.getName());
        assertNotNull(room.getCreatedAt());
    }

    @Test
    public void testCreateRoom() throws Exception {
        Room room = roomDao.create("games");
        assertNotNull(room);
        assertTrue(room.getId() > 0);
        assertEquals("games", room.getName());
        assertNotNull(room.getCreatedAt());
    }

    @Test
    public void testFindOrCreateRoom() throws Exception {
        Room firstRoom = roomDao.findOrCreate("games");
        Room secondRoom = roomDao.findOrCreate("games");
        assertNotNull(firstRoom);
        assertNotNull(secondRoom);
        assertEquals(firstRoom.getId(), secondRoom.getId());
    }

    @Test
    public void testFindAllSorted() throws Exception {
        roomDao.findOrCreate("games");
        roomDao.findOrCreate("musics");
        roomDao.findOrCreate("books");
        List<Room> rooms = roomDao.findAll();

        assertEquals("books", rooms.get(0).getName());
        assertEquals("games", rooms.get(1).getName());
        assertEquals("general", rooms.get(2).getName());
        assertEquals("musics", rooms.get(3).getName());
    }
    @Test
    public void testFindByNameNotFound() throws Exception {
        Room room = roomDao.findByName("unknown");
        assertNull(room);
    }
}

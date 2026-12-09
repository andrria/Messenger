package messenger.db;
import messenger.exception.UsernameTakenException;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {
    private Database db;
    private UserDao userDao;

    @BeforeEach
    public void setUp() throws Exception {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root",
                "andria2k10");
        userDao = new UserDao(db);
        try (Connection connection = db.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("DELETE FROM messages");
            statement.execute("DELETE FROM users");
        }
    }
    @Test
    public void testRegister() throws Exception {
        User user = userDao.register("andria", "1234");
        assertNotNull(user);
        assertTrue(user.getId() > 0);
        assertEquals("andria", user.getUsername());
        assertEquals("1234", user.getPassword());
        assertNotNull(user.getCreatedAt());
    }
    @Test
    public void testRegisterDuplicateUsername() throws Exception {
        userDao.register("andria", "1234");
        assertThrows(UsernameTakenException.class, () -> {
            userDao.register("andria", "6079");
        });
    }
    @Test
    public void testFindByUsername() throws Exception {
        userDao.register("andria", "1234");
        User user = userDao.findByUsername("andria");
        assertNotNull(user);
        assertEquals("andria", user.getUsername());
        assertEquals("1234", user.getPassword());
    }
    @Test
    public void testFindByUsernameNotFound() throws Exception {
        User user = userDao.findByUsername("andria167");
        assertNull(user);
    }
    @Test
    public void testFindById() throws Exception {
        User registeredUser = userDao.register("andria", "1234");
        User foundUser = userDao.findById(registeredUser.getId());

        assertNotNull(foundUser);
        assertEquals(registeredUser.getId(), foundUser.getId());
        assertEquals("andria", foundUser.getUsername());
    }
    @Test
    public void testCheckLoginCorrectPassword() throws Exception {
        userDao.register("andria", "1234");
        User user = userDao.checkLogin("andria", "1234");

        assertNotNull(user);
        assertEquals("andria", user.getUsername());
    }
    @Test
    public void testCheckLoginWrongPassword() throws Exception {
        userDao.register("andria", "1234");
        User user = userDao.checkLogin("andria", "wrong");
        assertNull(user);
    }
}

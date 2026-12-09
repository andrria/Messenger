package messenger.server;
import messenger.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CommandParserTest {
    private CommandParser parser = new CommandParser();

    @Test
    public void testRegister() throws Exception {
        Command command = parser.parse("REGISTER andria 1234");
        assertEquals("REGISTER", command.getName());
        assertEquals("andria", command.getArgs().get(0));
        assertEquals("1234", command.getArgs().get(1));
    }
    @Test
    public void testLogin() throws Exception {
        Command command = parser.parse("LOGIN andria 1234");
        assertEquals("LOGIN", command.getName());
        assertEquals(2, command.getArgs().size());
    }

    @Test
    public void testMessageWithSpaces() throws Exception {
        Command command = parser.parse("MSG hello everyone");
        assertEquals("MSG", command.getName());
        assertEquals("hello everyone", command.getArgs().get(0));
    }

    @Test
    public void testHistory() throws Exception {
        Command command = parser.parse("HISTORY");
        assertEquals("HISTORY", command.getName());
        assertTrue(command.getArgs().isEmpty());
    }

    @Test
    public void testUsers() throws Exception {
        Command command = parser.parse("USERS");
        assertEquals("USERS", command.getName());
        assertTrue(command.getArgs().isEmpty());
    }

    @Test
    public void testQuit() throws Exception {
        Command command = parser.parse("QUIT");
        assertEquals("QUIT", command.getName());
        assertTrue(command.getArgs().isEmpty());
    }

    @Test
    public void testJoin() throws Exception {
        Command command = parser.parse("JOIN games");
        assertEquals("JOIN", command.getName());
        assertEquals("games", command.getArgs().get(0));
    }

    @Test
    public void testRooms() throws Exception {
        Command command = parser.parse("ROOMS");
        assertEquals("ROOMS", command.getName());
        assertTrue(command.getArgs().isEmpty());
    }

    @Test
    public void testPrivateMessageWithSpaces() throws Exception {
        Command command = parser.parse("W saba come to games!");
        assertEquals("W", command.getName());
        assertEquals("saba", command.getArgs().get(0));
        assertEquals("come to games!", command.getArgs().get(1));
    }

    @Test
    public void testLowercaseCommand() throws Exception {
        Command command = parser.parse("msg hello");
        assertEquals("MSG", command.getName());
        assertEquals("hello", command.getArgs().get(0));
    }

    @Test
    public void testEmptyCommand() {
        assertThrows(InvalidCommandException.class, () -> parser.parse(""));
    }

    @Test
    public void testUnknownCommand() {
        InvalidCommandException exception = assertThrows(InvalidCommandException.class,
                () -> parser.parse("HELLO"));
        assertEquals("Unknown command: HELLO", exception.getMessage());
    }

    @Test
    public void testRegisterWithMissingArgument() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("REGISTER andria"));
    }

    @Test
    public void testMessageWithoutText() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("MSG"));
    }
    @Test
    public void testHistoryWithExtraArgument() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("HISTORY something"));
    }
    @Test
    public void testPrivateMessageWithoutText() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("W saba"));
    }
    @Test
    public void testLowercaseLogin() throws Exception {
        Command command = parser.parse("login andria 1234");
        assertEquals("LOGIN", command.getName());
        assertEquals("andria", command.getArg(0));
        assertEquals("1234", command.getArg(1));
    }
    @Test
    public void testTooManyArguments() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("LOGIN andria 1234 blala"));
    }

}

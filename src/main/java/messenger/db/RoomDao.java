package messenger.db;
import messenger.model.Room;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RoomDao {
    private Database db;
    public RoomDao(Database db) {
        this.db = db;
    }
    public Room findByName(String name) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE name = ?";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);

            ResultSet result = statement.executeQuery();
            if (result.next()) {
                int id = result.getInt("id");
                Timestamp timestamp = result.getTimestamp("created_at");
                return new Room(id, name, timestamp.toLocalDateTime());
            } else {
                return null;
            }
        }
    }
    public Room create(String name) throws SQLException {
        String sql = "INSERT INTO rooms (name) VALUES (?)";

        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.executeUpdate();
            ResultSet keys = statement.getGeneratedKeys();
            if(keys.next()) {
                return findById(keys.getInt(1));
            } else {
                throw new SQLException("Could not create room");
            }
        }
    }
    public Room findOrCreate(String name) throws SQLException {
        Room room = findByName(name);
        if(room != null) {
            return room;
        }else {
            return create(name);
        }
    }

    public List<Room> findAll() throws SQLException {
        String sql = "SELECT * FROM rooms ORDER BY name ASC";
        List<Room> rooms = new ArrayList<>();
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            while (result.next()) {
                int id = result.getInt("id");
                String name = result.getString("name");
                Timestamp timestamp = result.getTimestamp("created_at");

                rooms.add(new Room(id, name, timestamp.toLocalDateTime()));
            }
        }
        return rooms;
    }
    private Room findById(int id) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE id = ?";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            ResultSet result = statement.executeQuery();

            if (result.next()) {
                String name = result.getString("name");
                Timestamp timestamp = result.getTimestamp("created_at");
                return new Room(id, name, timestamp.toLocalDateTime());
            }else {
                return null;
            }
        }
    }
}

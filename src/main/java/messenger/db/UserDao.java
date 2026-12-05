package messenger.db;
import messenger.exception.UsernameTakenException;
import messenger.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
public class UserDao {
    private Database db;
    public UserDao(Database db){
        this.db = db;
    }

    public User register(String username, String password) throws SQLException, UsernameTakenException{
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();
            if(keys.next()) {
                return findById(keys.getInt(1));
            } else {
                throw new SQLException("Could not register user");
            }

        }catch (SQLIntegrityConstraintViolationException e) {
            throw new UsernameTakenException(username);
        }
    }
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet result = statement.executeQuery();

            if (result.next()){
                int id = result.getInt("id");
                String password = result.getString("password");
                Timestamp timestamp = result.getTimestamp("created_at");
                return new User(id, username, password, timestamp.toLocalDateTime());
            }else {
                return null;
            }
        }
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            ResultSet result = statement.executeQuery();
            if(result.next()) {
                String username = result.getString("username");
                String password = result.getString("password");
                Timestamp timestamp = result.getTimestamp("created_at");

                return new User(id, username, password, timestamp.toLocalDateTime());
            }else {
                return null;
            }
        }
    }

    public User checkLogin(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);

            ResultSet result = statement.executeQuery();

            if(result.next()) {
                int id = result.getInt("id");
                Timestamp timestamp = result.getTimestamp("created_at");

                return new User(id, username, password, timestamp.toLocalDateTime());
            } else {
                return null;
            }
        }
    }
}

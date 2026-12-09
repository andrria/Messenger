package messenger.db;
import messenger.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class MessageDao {
    private Database db;
    public MessageDao(Database db) {
        this.db = db;
    }
    public Message saveRoomMessage(int senderId, int roomId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, room_id, text) VALUES (?, ?, ?)";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, senderId);
            statement.setInt(2, roomId);
            statement.setString(3, text);
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();
            if(keys.next()) {
                return findById(keys.getInt(1));
            } else {
                throw new SQLException("Could not save message");
            }
        }
    }
    public Message savePrivateMessage(int senderId, int receiverId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, text) VALUES (?, ?, ?)";

        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, senderId);
            statement.setInt(2, receiverId);
            statement.setString(3, text);
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();

            if(keys.next()) {
                return findById(keys.getInt(1));
            } else {
                throw new SQLException("Could not save message");
            }
        }
    }
    public Message findById(int id) throws SQLException {
        String sql = "SELECT messages.*, users.username AS sender_name "
                + "FROM messages "
                + "JOIN users ON messages.sender_id = users.id "
                + "WHERE messages.id = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            ResultSet result = statement.executeQuery();
            if(result.next()) {
                int senderId = result.getInt("sender_id");
                String senderName = result.getString("sender_name");
                int roomId1 = result.getInt("room_id");
                Integer roomId;
                if (result.wasNull()) {
                    roomId = null;
                } else {
                    roomId = roomId1;
                }

                int receiverId1 = result.getInt("receiver_id");
                Integer receiverId;

                if (result.wasNull()) {
                    receiverId = null;
                } else {
                    receiverId = receiverId1;
                }

                String text = result.getString("text");
                Timestamp timestamp = result.getTimestamp("sent_at");

                return new Message(id, senderId, senderName, roomId,
                        receiverId, text, timestamp.toLocalDateTime());
            } else {
                return null;
            }
        }
    }

    public List<Message> findLastInRoom(int roomId, int limit) throws SQLException {
        String sql = "SELECT messages.*, users.username AS sender_name " +
                "FROM messages " +
                "JOIN users ON messages.sender_id = users.id " +
                "WHERE messages.room_id = ? " +
                "ORDER BY messages.id DESC LIMIT ?";;

        List<Message> messages = new ArrayList<>();
        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            statement.setInt(2, limit);

            ResultSet result = statement.executeQuery();

            while(result.next()) {
                int id = result.getInt("id");
                int senderId = result.getInt("sender_id");
                String senderName = result.getString("sender_name");
                int receiverId1 = result.getInt("receiver_id");
                Integer receiverId;

                if (result.wasNull()) {
                    receiverId = null;
                } else {
                    receiverId = receiverId1;
                }
                String text = result.getString("text");
                Timestamp timestamp = result.getTimestamp("sent_at");
                messages.add(new Message(id, senderId, senderName, roomId, receiverId, text, timestamp.toLocalDateTime()));
            }
        }
        Collections.reverse(messages);
        return messages;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages";
        try(Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet result = statement.executeQuery();
            if(result.next()) {
                return result.getInt(1);
            } else {
                throw new SQLException("Could not count messages");
            }
        }
    }
}

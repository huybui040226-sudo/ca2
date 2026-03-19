import java.sql.*;

public class MessageService {
    public static void save(String sender, String receiver, String content) throws Exception {
        Connection c = DBConnection.getConn();

        PreparedStatement ps = c.prepareStatement(
            "INSERT INTO messages(sender_id,receiver_id,content) VALUES(" +
            "(SELECT user_id FROM users WHERE username=?)," +
            "(SELECT user_id FROM users WHERE username=?),?)");

        ps.setString(1, sender);
        ps.setString(2, receiver);
        ps.setString(3, content);

        ps.executeUpdate();
    }
}
import java.sql.*;

public class UserService {

    public static void searchUser(String keyword) throws Exception {
        Connection c = DBConnection.getConn();
        PreparedStatement ps = c.prepareStatement(
            "SELECT username FROM users WHERE username LIKE ?");
        ps.setString(1, "%" + keyword + "%");

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            System.out.println(rs.getString("username"));
        }
    }
}
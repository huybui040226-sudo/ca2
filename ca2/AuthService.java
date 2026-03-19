import java.sql.*;

public class AuthService {
    public static boolean login(String user, String pass) throws Exception {
        Connection c = DBConnection.getConn();
        PreparedStatement ps = c.prepareStatement(
            "SELECT * FROM users WHERE username=? AND password=?");
        ps.setString(1, user);
        ps.setString(2, pass);
        return ps.executeQuery().next();
    }

    public static boolean register(String user, String pass) throws Exception {
        Connection c = DBConnection.getConn();
        PreparedStatement ps = c.prepareStatement(
            "INSERT INTO users(username,password,status) VALUES(?,?,?)");
        ps.setString(1, user);
        ps.setString(2, pass);
        ps.setString(3, "offline");
        return ps.executeUpdate() > 0;
    }
}
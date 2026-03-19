import java.sql.*;

public class DBConnection {
    public static Connection getConn() throws Exception {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/chatdb",
            "root",
            "123456"
        );
    }
}
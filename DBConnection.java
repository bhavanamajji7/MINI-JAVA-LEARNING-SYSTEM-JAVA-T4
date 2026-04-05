import java.sql.*;

public class DBConnection {

    static final String URL = "jdbc:mysql://localhost:3306/java_learning";
    static final String USER = "root";
    static final String PASSWORD = "Bhavana@7#"; // Updated password here
     
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
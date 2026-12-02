 import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bbau_library_management";

    private static final String USER = "root";

    private static final String PASSWORD = "your_password";

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    URL, USER, PASSWORD);

            System.out.println("Database Connected!");
            return con;

        } catch (Exception e) {

            System.out.println("Database Connection Failed!");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
            return null;
        }
    }
}
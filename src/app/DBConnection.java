package app;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:data/taskmanager.db";

    public static Connection getConnection() {
        try {
            // Force load SQLite driver
            Class.forName("org.sqlite.JDBC");

            Connection con = DriverManager.getConnection(URL);
            System.out.println("✅ SQLite connected");
            return con;

        } catch (Exception e) {
            System.out.println("❌ Database connection failed");
            e.printStackTrace();
            return null;
        }
    }
}

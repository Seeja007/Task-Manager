package app;

import java.sql.Connection;
import java.sql.Statement;

public class DBInit {

    public static void init() {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("❌ Database connection is NULL");
            return;
        }

        try (Statement st = con.createStatement()) {

            String categoryTable =
                    "CREATE TABLE IF NOT EXISTS categories (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL)";

            String taskTable =
                    "CREATE TABLE IF NOT EXISTS tasks (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT, " +
                    "description TEXT, " +
                    "due_date TEXT, " +
                    "priority TEXT, " +
                    "status TEXT, " +
                    "category_id INTEGER)";

            st.execute(categoryTable);
            st.execute(taskTable);

            System.out.println("✅ SQLite database initialized (tables ready)");

        } catch (Exception e) {
            System.out.println("❌ Table creation failed");
            e.printStackTrace();
        } finally {
            try {
                con.close();
            } catch (Exception ignored) {}
        }
    }
}

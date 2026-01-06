package app;

import app.models.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {

    // ---------------- CATEGORY ----------------
    public void addCategory(String name) {
        String sql = "INSERT INTO categories(name) VALUES(?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.executeUpdate();
            }

        } catch (Exception e) {
            System.out.println("❌ Failed to add category");
            e.printStackTrace();
        }
    }

    public List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM categories";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(new Category(
                            rs.getInt("id"),
                            rs.getString("name")
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ---------------- ADD TASK ----------------
    public void addTask(String title, String desc, LocalDate date,
                        Priority priority, int categoryId) {

        String sql = """
                INSERT INTO tasks
                (title, description, due_date, priority, status, category_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, title);
                ps.setString(2, desc);
                ps.setString(3, date.toString());
                ps.setString(4, priority.name());
                ps.setString(5, Status.TODO.name());
                ps.setInt(6, categoryId);
                ps.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- VIEW TASKS ----------------
    public List<Task> getTasks() {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(mapTask(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ---------------- DELETE TASK ----------------
    public boolean deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            return false;
        }
    }

    // ---------------- SEARCH ----------------
    public List<Task> searchByTitle(String keyword) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE title LIKE ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, "%" + keyword + "%");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(mapTask(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ---------------- SORT ----------------
    public List<Task> getTasksSortedByDate() {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY due_date";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(mapTask(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Task> getTasksSortedByPriority() {
        List<Task> list = new ArrayList<>();

        String sql = """
                SELECT * FROM tasks
                ORDER BY
                CASE priority
                    WHEN 'HIGH' THEN 1
                    WHEN 'MEDIUM' THEN 2
                    WHEN 'LOW' THEN 3
                END
                """;

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    list.add(mapTask(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ---------------- UPDATE STATUS ----------------
    public boolean updateTaskStatus(int id, Status status) {
        String sql = "UPDATE tasks SET status=? WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status.name());
                ps.setInt(2, id);
                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            return false;
        }
    }

    // ---------------- EXPORT CSV ----------------
    public void exportTasksToCSV() {
        String sql = "SELECT * FROM tasks";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql);
                 java.io.PrintWriter pw = new java.io.PrintWriter("data/tasks.csv")) {

                pw.println("ID,Title,Description,DueDate,Priority,Status,CategoryID");

                while (rs.next()) {
                    pw.println(
                            rs.getInt("id") + "," +
                            rs.getString("title") + "," +
                            rs.getString("description") + "," +
                            rs.getString("due_date") + "," +
                            rs.getString("priority") + "," +
                            rs.getString("status") + "," +
                            rs.getInt("category_id")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- HELPER ----------------
    private Task mapTask(ResultSet rs) throws SQLException {
        return new Task(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                LocalDate.parse(rs.getString("due_date")),
                Priority.valueOf(rs.getString("priority")),
                Status.valueOf(rs.getString("status")),
                rs.getInt("category_id")
        );
    }
}

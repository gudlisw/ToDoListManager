import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    // ADD a new task
    public void addTask(String title, String description, String priority, String dueDate) {
        String sql = "INSERT INTO tasks (title, description, priority, due_date) VALUES (?, ?, ?, ?)";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, priority);
            ps.setString(4, dueDate.isEmpty() ? null : dueDate);
            ps.executeUpdate();
            System.out.println("Task Added!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // GET all tasks
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks";
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Task t = new Task(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("status"),
                    rs.getString("priority"),
                    rs.getString("due_date") != null ? rs.getString("due_date") : "",
                    rs.getString("created_at")
                );
                tasks.add(t);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return tasks;
    }

    // SEARCH tasks by title
    public List<Task> searchTasks(String keyword) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE title LIKE ?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Task t = new Task(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("status"),
                    rs.getString("priority"),
                    rs.getString("due_date") != null ? rs.getString("due_date") : "",
                    rs.getString("created_at")
                );
                tasks.add(t);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return tasks;
    }

    // UPDATE a task
    public void updateTask(int id, String title, String description, 
                           String status, String priority, String dueDate) {
        String sql = "UPDATE tasks SET title=?, description=?, status=?, priority=?, due_date=? WHERE id=?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, status);
            ps.setString(4, priority);
            ps.setString(5, dueDate.isEmpty() ? null : dueDate);
            ps.setInt(6, id);
            ps.executeUpdate();
            System.out.println("Task Updated!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // DELETE a task
    public void deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id=?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Task Deleted!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
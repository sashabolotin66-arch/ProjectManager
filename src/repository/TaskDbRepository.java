package repository;

import domain.Comment;
import domain.Status;
import domain.Task;
import domain.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDbRepository implements TaskRepository {
    private final String url = "jdbc:postgresql://localhost:5432/ProjectManager";
    private final String user = "postgres";
    private final String password = "";

    @Override
    public void save(Task task, int projectId, int parent_id) {
        String sql = "INSERT INTO tasks (description, status, project_id, assigned_login, parent_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, task.getDescription());
            stmt.setString(2, task.getStatus().name());
            stmt.setInt(3, projectId);
            stmt.setInt(5, parent_id == 0 ? java.sql.Types.NULL : parent_id);


            if (task.getAssigned() != null) {
                stmt.setString(4, task.getAssigned().GetLogin());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            stmt.executeUpdate();


            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                task.setId(keys.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void saveComment(Comment comment, int taskId) {
        String sql = "INSERT INTO comments (text, author_login, task_id, created_at) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, comment.getText());
            stmt.setString(2, comment.getAuthor().GetLogin());
            stmt.setInt(3, taskId);
            stmt.setTimestamp(4, Timestamp.valueOf(comment.getTime()));

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                comment.setId(keys.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateStatus(Task task) {
        String sql = "UPDATE tasks SET status = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getStatus().name());
            stmt.setInt(2, task.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteComment(int commentId) {
        String sql = "DELETE FROM comments WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, commentId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Task> findByProjectId(int projectId, UserRepository userRepo) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE project_id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int taskId = rs.getInt("id");
                String desc = rs.getString("description");
                String statusStr = rs.getString("status");
                String userLogin = rs.getString("assigned_login");
                int parentId = rs.getInt("parent_id");

                User worker = userRepo.findByLogin(userLogin);

                Task t = new Task(taskId,desc,Status.valueOf(statusStr),worker);
                t.setParentId(parentId);
                t.setId(taskId);
                t.changeStatus(Status.valueOf(statusStr));

                loadCommentsForTask(t, userRepo);

                tasks.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        List<Task> rootTasks = new ArrayList<>();

        for (Task t : tasks) {
            if (t.getParentId() == 0) {

                rootTasks.add(t);
            } else {

                for (Task parent : tasks) {
                    if (parent.getId() == t.getParentId()) {
                        parent.addSubTask(t);
                        break;
                    }
                }
            }
        }

        return rootTasks;
    }

    private void loadCommentsForTask(Task task, UserRepository userRepo) {
        String sql = "SELECT * FROM comments WHERE task_id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, task.getId());
            ResultSet rs = stmt.executeQuery();

            while(rs.next()) {
                int id = rs.getInt("id");
                String text = rs.getString("text");
                String authorLogin = rs.getString("author_login");

                User author = userRepo.findByLogin(authorLogin);
                if (author != null) {
                    Comment c = new Comment(text, author);
                    c.setId(id);
                    task.addComment(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
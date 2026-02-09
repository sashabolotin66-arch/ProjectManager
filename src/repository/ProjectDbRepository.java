package repository;

import domain.Project;
import domain.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDbRepository implements ProjectRepository {
    private final String url = "jdbc:postgresql://localhost:5432/ProjectManager";
    private final String user = "postgres";
    private final String password = "";

    @Override
    public void save(Project project) {
        String sql = "INSERT INTO projects (name, description, deadline, status) VALUES (?, ?, ?, ?)";


        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getDeadline());
            stmt.setString(4, project.getStatus().name());

            stmt.executeUpdate();


            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                project.setId(generatedKeys.getInt(1));
            }
            System.out.println("Project saved with ID " + project.GetID());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Project> findAll() {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT * FROM projects";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String desc = rs.getString("description");
                String deadline = rs.getString("deadline");
                String statusStr = rs.getString("status");

                Status status = Status.valueOf(statusStr);

                Project p = new Project(name, desc, deadline, status);
                p.setId(id);

                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Project project) {
        String sql = "UPDATE projects SET name=?, description=?, deadline=?, status=? WHERE id=?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getDeadline());
            stmt.setString(4, project.getStatus().name());
            stmt.setInt(5, project.GetID());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM projects WHERE id=?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
package repository;

import domain.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDBRepository implements UserRepository {

    private final String url = "jdbc:postgresql://localhost:5432/ProjectManager";
    private final String user = "postgres";
    private final String password = "";

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users (name, login, password, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, this.user, this.password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getName());
            stmt.setString(2, user.GetLogin());
            stmt.setString(3, user.GetPass());
            String roleStr = "LIMITED";
            if (user.GetRole() instanceof AdminAccess) roleStr = "ADMIN";
            if (user.GetRole() instanceof ManagerAccess) roleStr = "MANAGER";

            stmt.setString(4, roleStr);

            stmt.executeUpdate();


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public User findByLogin(String login) {
        String sql = "SELECT * FROM users WHERE login = ?";
        try (Connection conn = DriverManager.getConnection(url, this.user, this.password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                String name = rs.getString("name");
                String dbLogin = rs.getString("login");
                String dbPass = rs.getString("password");
                String roleStr = rs.getString("role");
                int projectId = rs.getInt("project_id");


                ALevelT level = ALevelT.valueOf(roleStr);
                Project userProject = null;
                if (projectId > 0) {
                    userProject = findProjectById(conn, projectId);
                }

                return new User(name, "status", level, dbLogin, dbPass, userProject);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void update(User user) {


            if (user.GetProject() != null) {
                String sql = "UPDATE users SET project_id = ? WHERE login = ?";

                try (Connection conn = DriverManager.getConnection(url, this.user, this.password);
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setInt(1, user.GetProject().GetID());
                    stmt.setString(2, user.GetLogin());
                    stmt.executeUpdate();

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                String sql = "DELETE FROM users WHERE login = ?";

                try (Connection conn = DriverManager.getConnection(url, this.user, this.password);
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setString(1, user.GetLogin());
                    stmt.executeUpdate();

                    System.out.println("Пользователь " + user.GetLogin() + " удален из базы (так как нет проекта).");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

    }

    @Override
    public List<User> findByProjectId(int projectId) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE project_id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                User u = new User(
                        rs.getString("name"),
                        "",
                        ALevelT.valueOf(rs.getString("role")),
                        rs.getString("login"),
                        rs.getString("password"),
                        null
                );
                list.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>();
    }

    private Project findProjectById(Connection conn, int projectId) {
        String sql = "SELECT * FROM projects WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                String desc = rs.getString("description");
                String deadline = rs.getString("deadline");
                String statusStr = rs.getString("status");

                Project p = new Project(name, desc, deadline, Status.valueOf(statusStr));
                p.setId(projectId);
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}

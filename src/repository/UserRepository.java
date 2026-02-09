package repository;

import domain.User;
import java.util.List;

public interface UserRepository {
    void save(User user);
    User findByLogin(String login);
    void update(User user);
    List<User> findByProjectId(int projectId);
    List<User> findAll();
}
package repository;

import domain.Project;
import java.util.List;

public interface ProjectRepository {
    void save(Project project);
    List<Project> findAll();
    void update(Project project);
    void delete(int id);

}

package repository;

import domain.Task;
import domain.Comment;
import domain.User;
import java.util.List;

public interface TaskRepository {
    void save(Task task, int projectId, int parent_id);

    void saveComment(Comment comment, int taskId);

    void updateStatus(Task task);

    void deleteComment(int commentId);

    List<Task> findByProjectId(int projectId, UserRepository userRepo);

}

package service;
import domain.*;
import repository.TaskDbRepository;
import repository.TaskRepository;

public class TaskService {
    Task task;
    private TaskRepository taskRepo;

    public TaskService(TaskRepository repo){
        this.taskRepo = repo;
    }

    public void createTask(Project project, String desc,User assign){
        this.task = new Task();
        task.setDescription(desc);
        task.setAssigned(assign);
        task.setStatus(Status.IN_PROGRESS);

        taskRepo.save(task,project.GetID(), task.getParentId());
        project.addTask(task);
    }

    public void createSubTask(Project project, int parentId, String desc, int projectId,User assign) {
        Task t = new Task(0, desc, Status.IN_PROGRESS, assign);
        taskRepo.save(t, projectId, parentId);
        project.addTask(t);
    }

    public void updateStatus(Task task){
        taskRepo.updateStatus(task);
    }


    public void addComment(Task task, Comment comment) {
        task.addComment(comment);
        taskRepo.saveComment(comment, task.getId());
    }

    public void deleteComment(Task task, int commentIndex) {
        if(commentIndex >=0 && commentIndex <= task.getComments().size()){
            Comment c = task.getComments().get(commentIndex);
            taskRepo.deleteComment(c.getId());
            task.getComments().remove(commentIndex);
        }
    }

}

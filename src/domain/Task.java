package domain;

import repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Task {
    private int id;
    private String description;
    private User assigned;
    private Status status = Status.IN_PROGRESS;
    private int parentId = 0;
    private List<Task> subTasks = new ArrayList<>();
    private ArrayList<Comment> comments = new ArrayList<>();

    public Task(int id, String description, Status status, User assigned) {
        this.id = id;
        this.description = description;
        this.status = status;
        this.assigned = assigned;
    }
    public Task(){}

    public void setAssigned(User assigned) {
        this.assigned = assigned;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public User getAssigned() {
        return assigned;
    }

    public Status getStatus() {
        return status;
    }


    public void changeStatus(Status status) {
        this.status = status;
    }

    public void addSubTask(Task task) {
        this.subTasks.add(task);
    }

    public List<Task> getSubTasks() {
        return subTasks;
    }

    public void setParentId(int parentId) {
        this.parentId = parentId;
    }

    public int getParentId() {
        return parentId;
    }

    public void printHierarchy(String indent) {
        String assigneeName = (assigned != null) ? assigned.getName() : "Unassigned";
        System.out.println(indent + "- [" + status + "] " + description + " (Assignee: " + assigneeName + ")");

        if (!comments.isEmpty()) {
            for (Comment c : comments) {
                String author = c.getAuthor().getName();
                System.out.println(indent + "      [Comm] " + author + ": " + c.getText() + " "+ c.getTime());
            }
        }

        for (Task sub : subTasks) {
            sub.printHierarchy(indent + "     ");
        }
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }


    public ArrayList<Comment> getComments() {
        return comments;
    }
}


package domain;

import java.util.ArrayList;
import java.util.List;

public class Project {
    private String name;
    private String description;
    private String deadline;
    private Status status = Status.IN_PROGRESS;
    private int id;
    ArrayList<User> users = new ArrayList<>();
    ArrayList<Task> tasks = new ArrayList<>();

    public Project(String name, String desc, String deadline, Status status) {
        this.name = name;
        this.description = desc;
        this.deadline = deadline;
        this.status =status;
    }

    public Project(){}

    public void setName(String name) {
        this.name = name;

    }

    public void setId(int id){
        this.id = id;
    }

    public int GetID() {
       return id;
    }

    public Status getStatus() {
        return status;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public String getDeadline(){return deadline;}

    public ArrayList<User> getStaff() {
        return users;
    }

    public User getStaffMember(int index) {
        if (index >= 0 && index < users.size()) {
            return users.get(index);
        }
        return null;
    }



    public void getInfo() {
        System.out.println(name);
        System.out.println(description);
        System.out.println(getStatus());
        System.out.println("Staff:");
        System.out.println(getStaffInfo());
        System.out.println("Tasks:");
        if (tasks.isEmpty()) {
            System.out.println("No tasks.");
        } else {
            for (Task t : tasks) {
                if (t.getParentId() == 0) {
                    t.printHierarchy("");
                }
            }
        }
    }

    public List<Task> getFlatTaskList() {
        List<Task> flatList = new ArrayList<>();
        for (Task t : this.tasks) {
            collectTasksRecursive(t, flatList);
        }
        return flatList;
    }

    private void collectTasksRecursive(Task current, List<Task> targetList) {
        targetList.add(current);


        if (current.getSubTasks() != null) {
            for (Task sub : current.getSubTasks()) {
                collectTasksRecursive(sub, targetList);
            }
        }
    }


    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setStaff(List<User> newStaff) {
        this.users = new ArrayList<>(newStaff);
    }

    public void addUser(User user) {
        if (this.users == null) {
            this.users = new ArrayList<>();
        }
        this.users.add(user);
    }

    public void removeEmp(int a) {
        users.remove(a);
    }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public ArrayList<Task> getTasks() {
        return tasks;
    }

    public String getStaffInfo() {
        if (users == null || users.isEmpty()) {
            return "Список сотрудников пуст.";
        }
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            sb.append(i + 1).append(". ")
                    .append(u.GetLogin())
                    .append(" (").append(u.getName()).append(")")
                    .append("\n");
        }


        return sb.toString();
    }
}

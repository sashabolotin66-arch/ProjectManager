package domain;

import service.*;

import java.util.List;
import java.util.Scanner;

public class AdminAccess implements AccessLevel {
    @Override
    public ProjectCreator getProjectCreator(ProjectService service) {
        return new ProjectCreator(service);
    }

    @Override
    public boolean CanEdit() {
        return true;
    }

    @Override
    public boolean CanCreateTasks() {
        return true;
    }

    @Override
    public boolean CanEditStaff() {
        return true;
    }

    @Override
    public Project Choosing(ProjectService service, User user, Scanner sc) {
        if (service.size() == 0) {
            System.out.println("Нет доступных проектов.");
            return null;
        }

        for (int i = 0; i < service.size(); i++) {
            System.out.println(i + " - " + service.get(i).getName());
        }
        System.out.println("Choose ID of a project");
        int n = sc.nextInt();
        sc.nextLine();
        return service.get(n);
    }

    @Override
    public Task ChoosingTask(Project project, User user, Scanner sc) {
        List<Task> allTasksFlat = project.getFlatTaskList();
        if (project.getTasks().isEmpty()) {
            System.out.println("No tasks available.");
            return null;
        }

        System.out.println("Task list:");
        for (int i = 0; i < allTasksFlat.size(); i++) {
            Task t = allTasksFlat.get(i);
            String prefix = (t.getParentId() == 0) ? "" : "   └─ ";
            System.out.println(i + " - " + prefix + t.getDescription() + " [" + t.getStatus() + "] -> " + t.getAssigned().getName());
        }

        System.out.println("Select task number:");
        int choice = sc.nextInt();
        sc.nextLine();
        if (choice < 0 || choice >= allTasksFlat.size()) {
            System.out.println("Invalid number!");
            return null;
        }

        return allTasksFlat.get(choice);
    }
}

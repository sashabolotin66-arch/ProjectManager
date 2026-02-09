package domain;

import service.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LimitedAccess implements AccessLevel {
    @Override
    public ProjectCreator getProjectCreator(ProjectService service) {
        return null;
    }

    @Override
    public boolean CanEdit() {
        return false;
    }

    @Override
    public boolean CanCreateTasks() {
        return false;
    }

    @Override
    public boolean CanEditStaff() {
        return false;
    }

    @Override
    public Project Choosing(ProjectService service, User user, Scanner sc) {
        return user.GetProject();
    }


    @Override
    public Task ChoosingTask(Project project, User user, Scanner sc) {
        List<Task> allTasks = project.getFlatTaskList();
        List<Task> myTasks = new ArrayList<>();

        for (Task t : allTasks) {
            if (t.getAssigned() != null && t.getAssigned().GetLogin().equals(user.GetLogin())) {
                myTasks.add(t);
            }
        }

        if (myTasks.isEmpty()) {
            System.out.println("You have no tasks.");
            return null;
        }

        System.out.println("Tasks");
        for (int i = 0; i < myTasks.size(); i++) {
            Task t = myTasks.get(i);

            String type = (t.getParentId() == 0) ? "[Root]" : "[Sub] ";

            System.out.println((i) + ". " + type + " " + t.getDescription() + " [" + t.getStatus() + "]");
        }


        System.out.print("choose a task: ");
        int choice = -1;

        if (sc.hasNextInt()) {
            choice = sc.nextInt();
            sc.nextLine();
        } else {
            sc.nextLine();
        }

        if (choice < 0 || choice >= myTasks.size()) {
            System.out.println("Invalid choice");
            return null;
        }

        return myTasks.get(choice);
    }

}

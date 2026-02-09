package app;

import domain.*;
import repository.*;
import service.*;
import java.util.Scanner;
import java.util.ArrayList;

public class App {

    public static void main(String[] args) {
        new App().run();
    }

    void run() {
        Scanner sc = new Scanner(System.in);
        UserRepository UserRepo = new UserDBRepository();
        ProjectRepository ProjRepo = new ProjectDbRepository();
        TaskRepository tRepo = new TaskDbRepository();
        UserService userv = new UserService(UserRepo);
        TaskService tserv = new TaskService(tRepo);
        ProjectService service = new ProjectService(ProjRepo, UserRepo, tRepo);



        while (true) {
            User user = authorization(sc, userv);
            if (user == null) {
                System.out.println("try again");
                continue;
            }
            if (user.GetProject() != null) {
                for (Project Project : service.getAll()) {
                    if (Project.GetID() == user.GetProject().GetID()) {
                        user.setProject(Project);
                        break;
                    }
                }
            }

            AccessLevel access = user.GetRole();

            while (true) {
                System.out.println("User: " + user.getName());
                System.out.println("Choose the option \r\n" +
                        "1 - create new project \r\n" +
                        "2 - edit/view project \r\n" +
                        "3 - show information lists for all projects(administrators only)\n" +
                        "0 - exit");
                int command = sc.nextInt();
                sc.nextLine();
                switch (command) {
                    case 1:
                        createProject(sc, user, service, userv);
                        break;
                    case 2:
                        editProject(sc, user, service, userv,tserv,access );
                        break;
                    case 3:
                        ListOfAllprojects(service, user);
                        break;



                    default:
                        if (command != 0) {
                            System.out.println("Unknown command");
                        }
                        break;
                }
                if (command == 0) {
                    break;
                }
            }
        }
    }

    Project ChoosingChecker(Scanner sc, User user, ProjectService service, AccessLevel access) {
        return access.Choosing(service, user, sc);
    }

    User authorization(Scanner sc, UserService userv) {
        System.out.println("Login:");
        String login = sc.nextLine();
        System.out.println("Password");
        String password = sc.nextLine();
        return userv.login(login, password);
    }

    void createEmployee(Scanner sc, ProjectCreator creator, UserService userv) {
        System.out.println("Enter a full name of the employee");
        String name = sc.nextLine();
        System.out.println("Enter a role of the employee");
        String status = sc.nextLine();
        AccessLevel access;
        System.out.println("Choose the access level: \r\n" +
                "1 - Common employee \r\n" +
                "2 - Project manager \r\n" +
                "3 - Administrator \r\n" +
                "");
        int role = sc.nextInt();
        sc.nextLine();
        ALevelT level = ALevelT.values()[role - 1];
        System.out.println("Enter login");
        String log = sc.nextLine();
        System.out.println("Enter password");
        String pass = sc.nextLine();

        User user1 = new User(name, status, level, log, pass, creator.getProj());
        creator.addStaff(user1);
        userv.add(user1);
    }

    void createProject(Scanner sc, User user, ProjectService service, UserService userv) {
        {
            ProjectCreator creator = user.requestCreator(service);
            if (creator == null) {
                System.out.println("no");
                return;
            }
            creator.start();
            System.out.println("Enter a title of the project:");
            String name = sc.nextLine();
            System.out.println("Enter a description of the projeect:");
            String desc = sc.nextLine();
            System.out.println("Enter a deadline of the projeect:");
            String deadline = sc.nextLine();
            creator.Create(name, desc, deadline);
            System.out.println("Enter amount of researchers:");
            int n = sc.nextInt();
            sc.nextLine();
            for (int l = 0; l < n; l++) {
                createEmployee(sc, creator, userv);
            }
            creator.finish();
            return;

        }
    }

    void editProject(Scanner sc, User user, ProjectService service, UserService userv,TaskService tserv, AccessLevel access) {
        {
            Project project = ChoosingChecker(sc, user, service, access);
            while (true) {
                project.getInfo();
                System.out.println("Choose edit interaction option:\n" +
                        "1 - change a title of a project\n" +
                        "2 - change a description of a project\n" +
                        "3 - change project status\n" +
                        "4 - deadline change\n" +
                        "5 - Employees interaction menu(only for administrators)\n" +
                        "6 - Task Manager\n" +
                        "0 - exit\n" +
                        "");
                int comm = sc.nextInt();
                sc.nextLine();
                if (comm == 1) {
                    if(access.CanEdit()){
                    System.out.println("Enter a new title");
                    String str = sc.nextLine();
                    service.editName(project, str);
                    }else {
                        System.out.println("You can't do this :(");
                    }
                }
                if (comm == 2) {
                    if(access.CanEdit()){
                    System.out.println("Enter a new description");
                    String str = sc.nextLine();
                    service.editDescrip(project, str);
                    }else {
                        System.out.println("You can't do this :(");
                    }
                }
                if (comm == 3) {
                    if(access.CanEdit()){
                    System.out.println("Enter status:\n" +
                            "0 - in process\n" +
                            "1 - finished\n" +
                            "");
                    int a = sc.nextInt();
                    service.editStatus(project, Status.values()[a]);
                    }else {
                        System.out.println("You can't do this :(");
                    }
                }

                if (comm == 4) {
                    if (access.CanEdit()) {
                        System.out.println("Enter new deadline");
                        String deadline = sc.nextLine();
                        service.editDeadline(project, deadline);
                    }else {
                        System.out.println("You can't do this :(");
                    }

                }

                if (comm == 5) {
                    if(access.CanEditStaff()){
                    while (true) {
                        System.out.println(project.getStaffInfo());
                        System.out.println("Choose employees interaction option:\n" +
                                "1 - add an employee\n" +
                                "2 - remove an employee\n" +
                                "0 - exit");
                        int userControl = sc.nextInt();
                        sc.nextLine();
                        if (userControl == 0) {
                            break;
                        }
                        if (userControl == 1) {
                            System.out.println("Enter a full name of the employee");
                            String name = sc.nextLine();
                            System.out.println("Enter a role of the employee");
                            String role = sc.nextLine();
                            System.out.println("Enter login");
                            String log = sc.nextLine();
                            System.out.println("Enter password");
                            String pass = sc.nextLine();
                            System.out.println("Choose the access level: \r\n" +
                                    "1 - Common employee \r\n" +
                                    "2 - Project manager \r\n" +
                                    "3 - Administrator \r\n" +
                                    "");
                            int accss = sc.nextInt();
                            sc.nextLine();
                            ALevelT level = ALevelT.values()[accss - 1];
                            User nuser = new User(name, role, level, log, pass, project);
                            project.addUser(nuser);
                            userv.add(nuser);
                            userv.update(nuser);

                        }

                        if (userControl == 2) {
                            System.out.println(project.getStaffInfo());
                            System.out.println("Choose an employee's ID");
                            int emp = sc.nextInt();
                            sc.nextLine();
                            User userRem = project.getStaffMember(emp-1);

                            if (userRem != null) {

                                userRem.setProject(null);

                                userv.update(userRem);

                                service.removeEmpl(project, emp-1);

                            }

                        }

                    }
                    }
                    else {
                        System.out.println("Sorry you can't do this...\r\n");
                    }
                }

                if (comm == 6) {

                    System.out.println("1 - create new task");
                    System.out.println("2 - edit task (status/comments)");
                    int taskComm = sc.nextInt();
                    sc.nextLine();

                    if (taskComm == 1) {

                        if (access.CanCreateTasks()) {
                            System.out.println("Description:");
                            String desc = sc.nextLine();

                            System.out.println("Set an assignee:");
                            System.out.println(project.getStaffInfo());

                            int staffId = sc.nextInt();
                            sc.nextLine();


                            try {
                                tserv.createTask(project,desc, project.getStaffMember(staffId -1));
                                System.out.println("Task is created!");

                            } catch (Exception e) {
                                System.out.println("Error.");
                            }

                        } else {
                            System.out.println("You can't do this.");
                        }
                    }

                    else if (taskComm == 2) {

                        Task task = access.ChoosingTask(project, user, sc);

                        if (task != null) {
                            System.out.println("Task: " + task.getDescription());
                            System.out.println("Status: " + task.getStatus());
                            System.out.println("Change");
                            System.out.println("1 - Status");
                            System.out.println("2 - add comment");
                            System.out.println("3 - delete comment");

                            int editT = sc.nextInt();
                            sc.nextLine();

                            if (editT == 1) {
                                System.out.println("0 - In Progress, 1 - Done");
                                int st = sc.nextInt();
                                sc.nextLine();
                                task.changeStatus(Status.values()[st]);
                                tserv.updateStatus(task);
                                System.out.println("Status changed.");
                            }
                            if (editT == 2) {
                                System.out.println("Enter comment:");
                                String txt = sc.nextLine();
                                tserv.addComment(task,new Comment(txt, user));
                                System.out.println("Comment is added.");
                            }

                            if (editT == 3) {
                                ArrayList<Comment> comments = task.getComments();
                                if (comments.isEmpty()) {
                                    System.out.println("There is no comments.");
                                } else {
                                    for (int i = 0; i < comments.size(); i++) {
                                        Comment c = comments.get(i);
                                        System.out.println(i + ". " + c.getAuthor().getName() + ": " + c.getText());
                                    }

                                    System.out.println("Id of the comment you want to delete:");
                                    int commIdx = sc.nextInt();
                                    sc.nextLine();

                                    if (commIdx >= 0 && commIdx < comments.size()) {
                                        Comment targetComm = comments.get(commIdx);

                                        boolean isAuthor = targetComm.getAuthor().GetLogin().equals(user.GetLogin());
                                        boolean isAdmin = user.GetRole() instanceof AdminAccess;
                                        boolean isManager = user.GetRole() instanceof ManagerAccess;

                                        if (isAuthor || isAdmin || isManager) {

                                            tserv.deleteComment(task, commIdx);

                                            System.out.println("Comment is deleted.");
                                        } else {
                                            System.out.println("You can delete only yours comments.");
                                        }
                                        // ---------------------

                                    } else {
                                        System.out.println("Invalid number.");
                                    }
                                }
                            }

                            if (editT == 4) {
                                System.out.println("Enter subtask description:");
                                String subDesc = sc.nextLine();


                                tserv.createSubTask(project, task.getId(), subDesc, project.GetID(), task.getAssigned());
                                System.out.println("Subtask added!");
                            }

                        }
                    }


                }
                if (comm == 0) {
                    return;
                }
            }
        }

    }

    void ListOfAllprojects(ProjectService service, User user) {
        if (user.GetRole().CanEditStaff()) {
            for (int i = 0; i < service.size(); i++) {
                service.get(i).getInfo();
                System.out.println();
            }
            return;
        } else {
            System.out.println("No access :(");
        }
    }

}
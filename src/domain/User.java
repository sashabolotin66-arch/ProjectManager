package domain;

import service.*;

public class User {
    String name;
    String status;
    String log;
    String pass;
    Project proj;
    AccessLevel access;

    public User(String name, String status, ALevelT level, String log, String pass, Project proj) {
        this.name = name;
        this.status = status;
        this.log = log;
        this.pass = pass;
        this.proj = proj;
        this.access = AccessAssign.create(level);
    }

    public void setProject(Project proj){
        this.proj = proj;
    }

    public ProjectCreator requestCreator(ProjectService service) {
        return access.getProjectCreator(service);
    }

    public String getName() {
        return name;
    }

    public Project GetProject() {
        return proj;
    }

    public String GetStatus() {
        return status;
    }

    public String GetLogin() {
        return log;
    }

    public String GetPass() {
        return pass;
    }

    public AccessLevel GetRole() {
        return access;
    }

}

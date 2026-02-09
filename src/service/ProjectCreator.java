package service;

import domain.*;

public class ProjectCreator {
    ProjectService serv;
    Project proj;

    public ProjectCreator(ProjectService serv) {
        this.serv = serv;
    }

    public void start() {
        this.proj = new Project();
    }

    public Project getProj() {
        return proj;
    }

    public void Create(String name, String description, String deadline) {
        proj.setName(name);
        proj.setDescription(description);
        proj.setDeadline(deadline);

    }

    public void addStaff(User user) {
        proj.addUser(user);
    }

    public void finish() {
        serv.add(proj);
    }
}

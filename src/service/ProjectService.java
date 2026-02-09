package service;

import domain.*;
import repository.*;

import java.util.ArrayList;
import java.util.List;

public class ProjectService {
    private ProjectRepository repository;
    private UserRepository userRepository;
    private TaskRepository taskRepository;

    public ProjectService(ProjectRepository repository,  UserRepository userRepository,TaskRepository taskRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public void add(Project project) {
        repository.save(project);
        List<User> staff = project.getStaff();

        if (staff != null && !staff.isEmpty()) {

            for (User employee : staff) {
                employee.setProject(project);
                userRepository.update(employee);

            }
        }

    }

    public List<Project> getAll() {
        List<Project> projects = repository.findAll();
        for (Project p : projects){
            List<User> staff = userRepository.findByProjectId(p.GetID());
            p.setStaff(new ArrayList<>(staff));

            List<Task> tasks = taskRepository.findByProjectId(p.GetID(),userRepository);
            for (Task t : tasks){
                p.addTask(t);
            }

        }
        return projects;
            }

    public Project get(int index) {
        List<Project> all = getAll();
        if (index >= 0 && index < all.size()) {
            return all.get(index);
        }
        return null;
    }

    public int size() {
        return getAll().size();
    }


    public void editName(Project p, String name) {
        p.setName(name);
        repository.update(p);
    }

    public void editDescrip(Project p, String desc) {
        p.setDescription(desc);
        repository.update(p);
    }


    public void editDeadline(Project p, String deadline) {
        p.setDeadline(deadline);
        repository.update(p);
    }

    public void editStatus(Project p, Status status) {
        p.setStatus(status);
        repository.update(p);
    }






    public void removeEmpl(Project proj, int a) {
        proj.removeEmp(a);
    }

}

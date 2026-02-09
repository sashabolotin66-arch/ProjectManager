package service;

import domain.*;
import repository.UserRepository;

import java.util.ArrayList;

public class UserService {
    private UserRepository repository;

    public void add(User user) {
        repository.save(user);
    }

    public void update(User user){
        repository.update(user);
    }

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User login(String login, String password) {
        User user = repository.findByLogin(login);

        if (user != null && user.GetPass().equals(password)) {
            return user;
        }
        return null;
    }
}

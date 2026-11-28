package soa.service;

import org.springframework.stereotype.Service;

import soa.model.User;
import soa.repository.UserRepository;

@Service
public class UserService {

    UserRepository UR;

    public UserService(UserRepository UR) {
        this.UR = UR;
    }

    public Object register(User user) {

        if (UR.findByUsername(user.getUsername()) != null) {
            return "Username already exists";
        }

        return UR.save(user);
    }

    public User login(String username, String password) {

        User user = UR.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }
}
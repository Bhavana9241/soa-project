package soa.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import soa.model.User;
import soa.service.JwtService;
import soa.service.UserService;

@RestController
@RequestMapping("auth")
public class AuthController {

    JwtService JS;
    UserService US;

    public AuthController(JwtService JS, UserService US) {
        this.JS = JS;
        this.US = US;
    }

    @PostMapping("register")
    public Object register(@RequestBody User user) {
        return US.register(user);
    }

    @PostMapping("login")
    public Object login(@RequestBody Map<String, String> data) {

        String username = data.get("username");
        String password = data.get("password");

        User user = US.login(username, password);

        if (user != null) {

            String token = JS.generateToken(username);

            return Map.of(
                "code", 200,
                "token", token
            );
        }

        return Map.of(
            "code", 401,
            "message", "Invalid username or password"
        );
    }
}
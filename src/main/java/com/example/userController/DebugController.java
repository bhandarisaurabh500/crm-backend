package com.example.userController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.User;
import com.example.userRepository.UserRepository;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @GetMapping("/create-admin")
    public String createAdmin() {

        User user = new User();
        user.setUsername("admin");
        user.setEmail("admin@gmail.com");
        user.setRole("ADMIN");
        user.setPassword(encoder.encode("admin123"));

        userRepository.save(user);

        return "ADMIN CREATED → username=admin, password=admin123";
    }
}

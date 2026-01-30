package com.example.userController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserTestController {

    @GetMapping("/user/test")
    public String testUser() {
        return "Access granted";
    }
}

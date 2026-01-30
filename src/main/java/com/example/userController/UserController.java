package com.example.userController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.entity.User;
import com.example.userService.UserService;

@Controller
public class UserController {

    @Autowired
    private UserService service;

    // ================= LOGIN PAGE =================
    @GetMapping("/userlogin")
    public String showLoginPage() {
        return "UserLogin";
    }

    // ================= LOGIN PROCESS =================
    @PostMapping("/user-login")
    public String processLogin(
            @RequestParam String username,
            @RequestParam String password,
            Model model) {

        try {
            boolean valid = service.verifyLogin(username, password);

            if (valid) {
                User user = service.findByUsername(username);

                model.addAttribute("username", user.getUsername());
                model.addAttribute("role", user.getRole());

                return "Dashboard";
            }

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "UserLogin";
        }

        model.addAttribute("error", "Invalid username or password");
        return "UserLogin";
    }

    // ================= LOGOUT =================
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/userlogin";
    }
}

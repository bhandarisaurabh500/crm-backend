package com.example.adminController;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.User;
import com.example.entity.UserDTO;
import com.example.userService.UserService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*")
@PreAuthorize("hasAuthority('ROLE_ADMIN')") // 👑 ADMIN ONLY
public class AdminController {

    @Autowired
    private UserService userService;

    // ✅ PROMOTE USER → ADMIN
    @PostMapping("/promote")
    public User promote(@RequestParam String email) {
        return userService.promoteToAdmin(email);
    }

    // ✅ GET ALL USERS
    @GetMapping("/users")
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ DELETE USER
    @DeleteMapping("/user/{id}")
    public String deleteUser(@PathVariable Long id) {   // ✅ FIXED
        userService.deleteUser(id);
        return "User deleted successfully";
    }
}

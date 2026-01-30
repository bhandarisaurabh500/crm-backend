package com.example.authController;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.entity.RegisterRequest;
import com.example.entity.User;
import com.example.entity.UserDTO;
import com.example.jwt.JwtUtil;
import com.example.userService.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    private final UserService service;
    private final JwtUtil jwtUtil;

    public AuthController(UserService service, JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    // ================= USER REGISTER =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        service.registerUser(req); // ROLE_USER
        return ResponseEntity.ok(
            Map.of("message", "User registered. Please verify OTP.")
        );
    }

    // ================= ADMIN REGISTER =================
    @PostMapping("/admin/register")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterRequest req) {
        service.registerAdmin(req); // ROLE_ADMIN
        return ResponseEntity.ok(
            Map.of("message", "Admin registered. Please verify OTP.")
        );
    }

    // ================= VERIFY OTP =================
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {

        String email = body.get("email");
        String otp = body.get("otp");

        if (service.verifyOtp(email, otp)) {
            return ResponseEntity.ok(
                Map.of("message", "OTP verified successfully")
            );
        }

        return ResponseEntity
            .badRequest()
            .body(Map.of("error", "Invalid or expired OTP"));
    }

    // ================= LOGIN (USER + ADMIN) =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody RegisterRequest request) {

        User user = service.findByUsername(request.getUsername());

        if (!user.isEnabled()) {
            return ResponseEntity
                .status(403)
                .body(Map.of("error", "OTP not verified"));
        }

        if (!service.verifyLogin(
                request.getUsername(),
                request.getPassword())) {
            return ResponseEntity
                .status(401)
                .body(Map.of("error", "Invalid credentials"));
        }

        String token =
            jwtUtil.generateToken(user.getUsername(), user.getRole());

        return ResponseEntity.ok(Map.of(
            "token", token,
            "user", new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
            )
        ));
    }
}

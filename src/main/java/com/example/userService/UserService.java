package com.example.userService;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.RegisterRequest;
import com.example.entity.User;
import com.example.entity.UserDTO;
import com.example.userRepository.UserRepository;

import jakarta.mail.internet.MimeMessage;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder encoder;

    private static final SecureRandom secureRandom = new SecureRandom();

    public UserService(UserRepository userRepository,
                       JavaMailSender mailSender,
                       PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.encoder = encoder;
    }

    // ================= USER REGISTER =================
    @Transactional
    public void registerUser(RegisterRequest req) {

        if (userRepository.existsByUsernameIgnoreCase(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole("ROLE_USER");
        user.setEnabled(false);

        String otp = generateOtp();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        userRepository.save(user);
        sendOtp(user.getEmail(), otp);
    }

    // ================= ADMIN REGISTER =================
    @Transactional
    public void registerAdmin(RegisterRequest req) {

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Admin already exists");
        }

        User admin = new User();
        admin.setUsername(req.getUsername());
        admin.setEmail(req.getEmail());
        admin.setPassword(encoder.encode(req.getPassword()));
        admin.setRole("ROLE_ADMIN");
        admin.setEnabled(false);

        String otp = generateOtp();
        admin.setOtp(otp);
        admin.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        userRepository.save(admin);
        sendOtp(admin.getEmail(), otp);
    }

    // ================= LOGIN =================
    public boolean verifyLogin(String username, String rawPassword) {

        User user = findByUsername(username);

        if (!user.isEnabled()) {
            throw new RuntimeException("OTP not verified");
        }

        return encoder.matches(rawPassword, user.getPassword());
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ================= OTP =================
    private String generateOtp() {
        return String.valueOf(100000 + secureRandom.nextInt(900000));
    }

    private void sendOtp(String email, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("CRM OTP Verification");
            helper.setText(
                "<h2>Your OTP:</h2><h1>" + otp +
                "</h1><p>Valid for 10 minutes</p>",
                true
            );

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send OTP email");
        }
    }

    // ================= OTP VERIFY =================
    @Transactional
    public boolean verifyOtp(String email, String otp) {

        User user = findByEmail(email);

        if (user.getOtp() == null ||
            user.getOtpExpiry().isBefore(LocalDateTime.now())) {

            user.setOtp(null);
            user.setOtpExpiry(null);
            userRepository.save(user);
            return false;
        }

        if (otp.equals(user.getOtp())) {
            user.setOtp(null);
            user.setOtpExpiry(null);
            user.setEnabled(true);
            userRepository.save(user);   // ✅ FIX
            return true;
        }

        return false;
    }

    // ================= ADMIN =================
    public User promoteToAdmin(String email) {
        User user = findByEmail(email);
        user.setRole("ROLE_ADMIN");
        return userRepository.save(user);
    }

    // ================= USERS =================
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(u -> new UserDTO(
                        u.getId(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getRole()))
                .collect(Collectors.toList());
    }

    public void deleteUser(Long id) {   // ✅ FIXED
        userRepository.deleteById(id);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

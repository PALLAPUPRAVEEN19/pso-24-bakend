package soa.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import soa.entity.Users;
import soa.repository.UserRepository;
import soa.util.JwtUtil;

@Service
public class UserService {

    private final UserRepository UR;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    public UserService(UserRepository UR, JwtUtil jwtUtil, PasswordEncoder encoder) {
        this.UR = UR;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    // ================= REGISTER =================
    public Map<String, Object> register(Users user) {

        Map<String, Object> response = new HashMap<>();

        try {
            // ✅ Encode password
            user.setPassword(encoder.encode(user.getPassword()));

            // ✅ Default role
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("USER");
            }

            UR.save(user);

            response.put("status", "success");
            response.put("message", "User Registered Successfully");

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
        }

        return response;
    }

    // ================= LOGIN =================
    public Map<String, Object> login(String email, String password) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<Users> userOpt = UR.findByUserEmail(email);

            if (userOpt.isPresent()) {

                Users user = userOpt.get();

                // ✅ Match encoded password
                if (encoder.matches(password, user.getPassword())) {

                    // ✅ Generate token with ROLE
                    String token = jwtUtil.generateToken(
                            user.getUserEmail(),
                            user.getRole()
                    );

                    response.put("status", "success");
                    response.put("token", token);
                    response.put("role", user.getRole()); // optional but useful

                } else {
                    response.put("status", "error");
                    response.put("message", "Invalid Password");
                }

            } else {
                response.put("status", "error");
                response.put("message", "User not found");
            }

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
        }

        return response;
    }
}
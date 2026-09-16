package soa.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import soa.dto.AuthResponseDTO;
import soa.entity.Users;
import soa.repository.UserRepository;
import soa.util.JwtUtil;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository repo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository repo, JwtUtil jwtUtil, PasswordEncoder encoder) {
        this.repo = repo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    // REGISTER
    public String register(Users user) {

        Optional<Users> existing = repo.findByUserEmail(user.getUserEmail());

        if (existing.isPresent()) {
            return "User already exists";
        }

        user.setPassword(encoder.encode(user.getPassword()));

        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        }

        repo.save(user);

        return "User Registered Successfully";
    }

    // LOGIN
    public AuthResponseDTO login(String email, String password) {

        Optional<Users> userOptional = repo.findByUserEmail(email);

        if (userOptional.isPresent()) {
            Users user = userOptional.get();
            if (encoder.matches(password, user.getPassword())) {

                String token = jwtUtil.generateToken(
                        user.getUserEmail(),
                        user.getRole()
                );

                return new AuthResponseDTO(token, user.getUserEmail(), user.getRole());
            }
        }

        return null;
    }
}
package com.sample.Assignment.Service;

import com.sample.Assignment.DTO.AuthRequest;
import com.sample.Assignment.DTO.RegisterRequest;
import com.sample.Assignment.Entity.User;
import com.sample.Assignment.Repository.UserRepository;
import com.sample.Assignment.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Handles user registration: creates user, encodes password, and generates a token.
     */
    public Map<String, String> register(RegisterRequest request) {
        // 1. Build the User entity
        var user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        // 2. Save to database
        userRepository.save(user);

        // 3. Generate token immediately
        String jwtToken = jwtService.generateToken(user);

        return Map.of("token", jwtToken);
    }

    /**
     * Handles user login: authenticates credentials and generates a token.
     */
    public Map<String, String> login(AuthRequest request) {
        // 1. Authenticate user using Spring Security Manager
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. If authentication successful (no exception thrown), load user details
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User authenticated but not found!"));

        // 3. Generate token
        String jwtToken = jwtService.generateToken(user);

        return Map.of("token", jwtToken);
    }
}

package com.cyberguard.auth;

import com.cyberguard.security.JwtService;
import com.cyberguard.user.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder,
                          AuthenticationManager authManager, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.authManager = authManager; this.jwt = jwt;
    }

    public record RegisterRequest(@NotBlank String fullName, @Email @NotBlank String email,
                                  @Size(min=8) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (users.findByEmail(request.email()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already registered"));
        Role role = users.count() == 0 ? Role.ADMIN : Role.ANALYST;
        AppUser user = users.save(new AppUser(request.fullName(), request.email(),
            encoder.encode(request.password()), role));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "message", "Account created", "email", user.getEmail(), "role", user.getRole().name()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        var user = users.findByEmail(request.email()).orElseThrow();
        var details = User.withUsername(user.getEmail()).password(user.getPassword())
            .authorities("ROLE_" + user.getRole().name()).build();
        return ResponseEntity.ok(Map.of("token", jwt.generateToken(details),
            "email", user.getEmail(), "fullName", user.getFullName(), "role", user.getRole().name()));
    }
}

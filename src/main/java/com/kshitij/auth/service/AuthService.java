package com.kshitij.auth.service;

import com.kshitij.auth.dto.request.LoginRequest;
import com.kshitij.auth.dto.request.RegisterRequest;
import com.kshitij.auth.dto.response.AuthResponse;
import com.kshitij.auth.dto.response.RegisterResponse;
import com.kshitij.auth.entity.AuthRole;
import com.kshitij.auth.entity.AuthUser;
import com.kshitij.auth.exception.UserAlreadyExistsException;
import com.kshitij.auth.repo.AuthRoleRepo;
import com.kshitij.auth.repo.AuthUserRepo;
import com.kshitij.auth.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AuthService {

    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final AuthUserRepo userRepo;
    private final AuthRoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(AuthUserRepo userRepo,
                       AuthRoleRepo roleRepo,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepo.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException(
                    "Username already taken: " + request.getUsername()
            );
        }

        AuthRole userRole = roleRepo.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "Default role ROLE_USER not found. " +
                        "Make sure data.sql is present and spring.sql.init.mode=always is set."
                ));

        AuthUser user = new AuthUser(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword())
        );
        user.setRoles(Set.of(userRole));

        AuthUser saved = userRepo.save(user);

        return new RegisterResponse(saved.getId(), saved.getUsername());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()
                )
        );

        String token = jwtUtil.generateToken(request.getUsername());
        return new AuthResponse(token, "Bearer");
    }
}

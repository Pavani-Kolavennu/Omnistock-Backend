package com.omnistock.auth;

import com.omnistock.auth.dto.LoginRequest;
import com.omnistock.auth.dto.LoginResponse;
import com.omnistock.auth.dto.RegisterRequest;
import com.omnistock.auth.security.JWTUtil;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository repository;
    private final JWTUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    public AuthService(UserRepository repository,
                       JWTUtil jwtUtil,
                       BCryptPasswordEncoder encoder) {

        this.repository = repository;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    public String register(RegisterRequest request) {

        if (repository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        if (!request.getRole().equals("MANAGER") &&
            !request.getRole().equals("CUSTOMER")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be MANAGER or CUSTOMER"
            );
        }

        User user = new User(
                request.getUsername(),
                encoder.encode(request.getPassword()),
                request.getRole()
        );

        repository.save(user);

        return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request) {

        User user = repository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid credentials"
                        )
                );

        if (!encoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        String token = jwtUtil.generate(
                user.getUsername(),
                user.getRole()
        );

        return new LoginResponse(
                token,
                user.getUsername(),
                user.getRole()
        );
    }
}
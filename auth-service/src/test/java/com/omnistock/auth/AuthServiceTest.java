package com.omnistock.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import com.omnistock.auth.dto.LoginRequest;
import com.omnistock.auth.dto.LoginResponse;
import com.omnistock.auth.dto.RegisterRequest;
import com.omnistock.auth.security.JWTUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository repository;
    @Mock
    private JWTUtil jwtUtil;
    @Spy
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @InjectMocks
    private AuthService service;

    @Test
    void registerSavesNewUserWithEncodedPassword() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("Password1!");
        request.setRole("CUSTOMER");
        when(repository.findByUsername("alice")).thenReturn(Optional.empty());

        assertEquals("User registered successfully", service.register(request));

        verify(repository).save(argThat(user ->
                user.getUsername().equals("alice")
                        && user.getRole().equals("CUSTOMER")
                        && encoder.matches("Password1!", user.getPassword())));
    }

    @Test
    void registerRejectsDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("Password1!");
        request.setRole("CUSTOMER");
        when(repository.findByUsername("alice"))
                .thenReturn(Optional.of(new User("alice", "encoded", "CUSTOMER")));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.register(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void registerRejectsUnsupportedRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("Password1!");
        request.setRole("ADMIN");
        when(repository.findByUsername("alice")).thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.register(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        LoginRequest request = mock(LoginRequest.class);
        User user = new User("alice", encoder.encode("Password1!"), "CUSTOMER");
        when(request.getUsername()).thenReturn("alice");
        when(request.getPassword()).thenReturn("Password1!");
        when(repository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(jwtUtil.generate("alice", "CUSTOMER")).thenReturn("token");

        LoginResponse response = service.login(request);

        assertEquals("token", response.getToken());
        assertEquals("alice", response.getUsername());
        assertEquals("CUSTOMER", response.getRole());
        verify(jwtUtil).generate("alice", "CUSTOMER");
    }

    @Test
    void loginRejectsUnknownUser() {
        LoginRequest request = mock(LoginRequest.class);
        when(request.getUsername()).thenReturn("missing");
        when(repository.findByUsername("missing")).thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void loginRejectsIncorrectPassword() {
        LoginRequest request = mock(LoginRequest.class);
        User user = new User("alice", encoder.encode("Password1!"), "CUSTOMER");
        when(request.getUsername()).thenReturn("alice");
        when(request.getPassword()).thenReturn("WrongPassword1!");
        when(repository.findByUsername("alice")).thenReturn(Optional.of(user));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void registerAcceptsManagerRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("manager");
        request.setPassword("Password1!");
        request.setRole("MANAGER");
        when(repository.findByUsername("manager")).thenReturn(Optional.empty());

        service.register(request);

        verify(repository).save(argThat(user ->
                user.getRole().equals("MANAGER")
                        && !user.getPassword().equals("Password1!")));
    }
}

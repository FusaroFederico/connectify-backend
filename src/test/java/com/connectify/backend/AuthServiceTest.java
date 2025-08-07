package com.connectify.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.connectify.backend.dto.AuthResponse;
import com.connectify.backend.dto.LoginRequest;
import com.connectify.backend.dto.RegisterRequest;
import com.connectify.backend.entity.User;
import com.connectify.backend.security.JwtService;
import com.connectify.backend.service.AuthenticationService;
import com.connectify.backend.service.UserService;

@ExtendWith(MockitoExtension.class)   // abilita Mockito per i test JUnit 5
public class AuthServiceTest {

    @Mock  // crea le dipendenze necessarie al Service
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authManager;

    @InjectMocks  // Inietta le dipendenze
    private AuthenticationService authenticationService;

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private User user;
    private UserDetails userDetails;

    @BeforeEach  
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testuser");
        loginRequest.setPassword("password123");
        
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("password123");
        
        user = new User();
        user.setUsername("testuser");
        user.setEmail("testuser@example.com");
        user.setPassword("encodedpassword");

        userDetails = org.springframework.security.core.userdetails.User.builder()
                .username("testuser")
                .password("encodedpassword")
                .authorities("USER")
                .build();
    }

    @Test
    void authenticate_ShouldReturnAuthResponseWithToken_WhenCredentialsAreValid() {
        // Simula il comportamento dell' AuthenticationManager
        Authentication authentication = mock(Authentication.class);
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        // Simula il comportamento del JwtService
        String expectedToken = "mocked-jwt-token";
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn(expectedToken);

        // Chiama il metodo authenticate del Service
        AuthResponse response = authenticationService.authenticate(loginRequest);

        // Verifica che la risposta non sia nulla
        assertNotNull(response);
        // Verifica che il token sia quello atteso
        assertEquals(expectedToken, response.getToken());

        // Verifica che i metodi authenticate e generateToken siano stati chiamati esattamente 1 volta
        verify(authManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, times(1)).generateToken(userDetails);
    }

    @Test
    void register_ShouldSaveNewUserWithEncodedPassword() {
        // Simula il comportamento del PasswordEncoder
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedpassword");

        // Chiama il metodo register del Service
        authenticationService.register(registerRequest);

        // Verifica che che il metodo userService.saveNewUser sia stato chiamato esattamente una volta
        // e che l'oggetto salvato abbia le proprietà corrette
        verify(userService, times(1)).saveNewUser(argThat(u -> 
            "newuser".equals(u.getUsername()) &&
            "newuser@example.com".equals(u.getEmail()) &&
            "encodedpassword".equals(u.getPassword())
        ));
    }
}

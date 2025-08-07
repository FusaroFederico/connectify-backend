package com.connectify.backend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.connectify.backend.controller.AuthenticationController;
import com.connectify.backend.dto.AuthResponse;
import com.connectify.backend.dto.LoginRequest;
import com.connectify.backend.dto.RegisterRequest;
import com.connectify.backend.repository.RoleRepository;
import com.connectify.backend.security.JwtService;
import com.connectify.backend.security.UserDetailsImplService;
import com.connectify.backend.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = AuthenticationController.class)  // WebMvcTest crea un contesto con solo i componenti necessari a testare il controller
@AutoConfigureMockMvc(addFilters = false) // Disabilita i filtri di sicurezza
public class AuthenticationControllerTest {
	
	@Autowired
    private MockMvc mockMvc;  // MockMvc permette di simulare richieste http senza avviare un server web completo

    @Autowired
    private ObjectMapper objectMapper;  // utile per convertire gli oggetti Java in stringhe JSON

    // dipendenze necessarie
    @MockitoBean   // crea un mock di authService e lo inietta direttamente nel controller
    private AuthenticationService authService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsImplService userDetailsImplService;
    @MockitoBean
    private RoleRepository roleRepository;
    
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private AuthResponse authResponse;
    
    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("password123");
        
        loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("testuser");
        loginRequest.setPassword("password123");
        
        authResponse = new AuthResponse("mocked_jwt_token");
    }
    
    // Test per endpoint "/api/auth/register"
    // Test con registerRequest valida
    @Test
    void register_ShouldReturnOkStatusAndMessageResponse_WhenRegistrationIsSuccessful() throws Exception {
        // Simula il comportamento del metodo authService.register
    	// questo non deve restituire nulla, infatti ha ritorno void
        doNothing().when(authService).register(any(RegisterRequest.class));

        // Simula la richiesta http all'endpoint "/api/auth/register" con body JSON che rappresenta una registerRequest
        // verifica che la risposta abbia status http 200 OK e che il messaggio contenuto nel body sia corretto
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Utente registrato correttamente."));
    }
    
    // Test con registerRequest non valida
    @Test
    void register_ShouldReturnBadRequest_WhenUsernameIsMissing() throws Exception {
        registerRequest.setUsername("");
        
        // verifica che la risposta in caso di richiesta non valida sia 400 Bad Request
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest());
    }
    
    // Test per endpoint "/api/auth/login"
    // Test con loginRequest valida
    @Test
    void login_ShouldReturnOkStatusAndAuthResponse_WhenLoginIsSuccessful() throws Exception {
        // Simula il comportamento del metodo authService.authenticate
    	// questo deve restituire un authResponse
        when(authService.authenticate(any(LoginRequest.class))).thenReturn(authResponse);

        // Simula la richiesta http all'endpoint "/api/auth/login" con body JSON che rappresenta una LoginRequest
        // verifica che la risposta abbia status http 200 OK e che nel body sia contenuto il token
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(authResponse.getToken()));
    }
    
    // Test con loginRequest non valida
    @Test
    void login_ShouldReturnBadRequest_WhenPasswordIsMissing() throws Exception {
        loginRequest.setPassword("");

        // verifica che la risposta in caso di richiesta non valida sia 400 Bad Request
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

}

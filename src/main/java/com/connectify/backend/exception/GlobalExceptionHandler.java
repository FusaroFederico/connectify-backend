package com.connectify.backend.exception;

import java.nio.file.AccessDeniedException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	// Validazione dei DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach((error) -> {
            String field = error.getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        
        HttpStatus status = HttpStatus.BAD_REQUEST;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Errore di Validazione",
        		getPath(request),
        		errors);
        
        return ResponseEntity.status(status).body(errorResponse);
    }

    // Login errato
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(WebRequest request) {

        HttpStatus status = HttpStatus.UNAUTHORIZED;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Credenziali non valide",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // Accesso negato, ruolo dell'utente non sufficiente per accedere all'endpoint
    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAccessDenied(WebRequest request) {

        HttpStatus status = HttpStatus.FORBIDDEN;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Accesso negato",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }

    // Token JWT scaduto o Firma JWT non valida
    @ExceptionHandler({ExpiredJwtException.class, SignatureException.class})
    public ResponseEntity<ErrorResponse> handleExpiredJwt(WebRequest request) {

        HttpStatus status = HttpStatus.UNAUTHORIZED;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Token JWT non valido o scaduto",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // Errori logici
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		ex.getMessage(),
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }

    // Violazione della sicurezza
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(SecurityException ex, WebRequest request) {

        HttpStatus status = HttpStatus.FORBIDDEN;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		ex.getMessage(),
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }

    // Vincoli DB (email e username unici)
    @ExceptionHandler({SQLIntegrityConstraintViolationException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> handleConstraintViolation(WebRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Esiste già un utente registrato con questo username o email",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // Risorsa non trovata
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(WebRequest request) {
        
        HttpStatus status = HttpStatus.NOT_FOUND;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"La risorsa richiesta non è stata trovata. Verificare che l'URL sia corretto",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // L'endpoint non supporta il metodo della richiesta Http
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleRequestMethodNotSupported(WebRequest request) {
        
        HttpStatus status = HttpStatus.METHOD_NOT_ALLOWED;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Il metodo HTTP utilizzato non è supportato per questa risorsa",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // Post non trovato
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound(WebRequest request) {
        
        HttpStatus status = HttpStatus.NOT_FOUND;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Post non trovato",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }

    // Eccezione generica
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        ex.printStackTrace(); // utile per debug locale

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        
        ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Si è verificato un errore imprevisto",
        		getPath(request)
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    // metodo per ottenere il path da una webRequest
    private String getPath(WebRequest request) {
        if (request instanceof ServletWebRequest) {
            return ((ServletWebRequest) request).getRequest().getRequestURI();
        }
        return "unknown";
    }
}

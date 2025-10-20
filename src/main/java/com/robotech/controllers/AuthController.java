package com.robotech.controllers;

import com.robotech.dto.AuthResponse;
import com.robotech.dto.LoginRequest;
import com.robotech.dto.RegisterRequest;
import com.robotech.security.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints para login y registro")
public class AuthController {

    private final AuthService authService;
    private final com.robotech.services.FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Operation(summary = "Login de usuario", description = "Autentica un usuario y retorna JWT token")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Registro de usuario", description = "Registra un nuevo usuario en el sistema")
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<String> register(
            @RequestParam("userData") String userDataJson,
            @RequestParam(value = "fotoPerfil", required = false) MultipartFile fotoPerfil) {
        
        try {
            RegisterRequest request = objectMapper.readValue(userDataJson, RegisterRequest.class);
            
            if (fotoPerfil != null && !fotoPerfil.isEmpty()) {
                try {
                    String fileName = fileStorageService.storeFile(fotoPerfil);
                    request.setFotoPerfil(fileName);
                } catch (Exception e) {
                    return ResponseEntity.badRequest().body("Error al procesar la foto de perfil: " + e.getMessage());
                }
            }
            
            authService.register(request);
            return ResponseEntity.ok("Usuario registrado correctamente. Espera aprobación del club.");
            
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Error en el formato de los datos: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error interno del servidor: " + e.getMessage());
        }
    }

    @Operation(summary = "Endpoint de prueba", description = "Verifica que el servicio de autenticación funciona")
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth service funcionando - " + java.time.LocalDateTime.now());
    }
}
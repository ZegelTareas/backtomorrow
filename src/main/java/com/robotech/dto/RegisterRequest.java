package com.robotech.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

@Data
@Schema(description = "Request para registro de usuario")
public class RegisterRequest {
    
    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del usuario", example = "Juan")
    private String nombre;
    
    @NotBlank(message = "El apellido es obligatorio")
    @Schema(description = "Apellido del usuario", example = "Perez")
    private String apellido;
    
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Schema(description = "Email del usuario", example = "juan@email.com")
    private String email;
    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    @Schema(description = "Contraseña del usuario", example = "123456")
    private String password;
    
    @Schema(description = "Foto de perfil en base64 o URL", example = "data:image/jpeg;base64,...")
    private String fotoPerfil;
    
    @Schema(description = "ID del club al que solicita unirse", example = "1")
    private Long clubId;
    
    @Schema(description = "Mensaje para el dueño del club", example = "Me gustaría unirme a su club")
    private String mensajeSolicitud;
    
    @Schema(description = "Roles del usuario", example = "[\"ROLE_USER\"]")
    private Set<String> roles;
}
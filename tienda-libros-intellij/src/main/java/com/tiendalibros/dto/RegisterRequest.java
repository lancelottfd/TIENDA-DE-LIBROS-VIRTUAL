package com.tiendalibros.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * No incluye el rol a propósito: todo registro público crea un CLIENTE.
 * Así nadie puede auto-asignarse el rol ADMIN.
 */
public record RegisterRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$",
                message = "El usuario debe ser un correo válido que termine en @gmail.com")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
        String password) {
}

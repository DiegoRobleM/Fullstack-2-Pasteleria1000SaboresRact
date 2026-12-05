package com.example.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lo que envía un administrador para editar una cuenta. Sin contraseña, se conserva la actual. */
public record UsuarioSolicitud(
		@NotBlank(message = "El nombre es obligatorio.") String nombre,
		@NotBlank(message = "El apellido es obligatorio.") String apellido,
		@NotBlank(message = "El correo es obligatorio.") @Email(message = "El correo debe ser válido.") String email,
		@Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.") String password,
		String rol,
		@NotBlank(message = "La dirección es obligatoria.") String direccion,
		String tipoPropiedad,
		@NotBlank(message = "La región es obligatoria.") String region,
		@NotBlank(message = "La comuna es obligatoria.") String comuna) {
}

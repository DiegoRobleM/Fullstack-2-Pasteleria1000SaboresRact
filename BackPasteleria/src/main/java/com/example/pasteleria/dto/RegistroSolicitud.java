package com.example.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lo que envía el front para crear una cuenta. No incluye el rol: siempre es "cliente". */
public record RegistroSolicitud(
		@NotBlank(message = "El nombre es obligatorio.") String nombre,
		@NotBlank(message = "El apellido es obligatorio.") String apellido,
		@NotBlank(message = "El correo es obligatorio.") @Email(message = "El correo debe ser válido.") String email,
		@NotBlank(message = "La contraseña es obligatoria.")
		@Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.") String password,
		@NotBlank(message = "La dirección es obligatoria.") String direccion,
		String tipoPropiedad,
		@NotBlank(message = "La región es obligatoria.") String region,
		@NotBlank(message = "La comuna es obligatoria.") String comuna) {
}

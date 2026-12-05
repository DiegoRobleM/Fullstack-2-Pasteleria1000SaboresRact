package com.example.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Lo que envía el formulario de contacto. El nombre es opcional. */
public record ConsultaSolicitud(
		String nombre,
		@NotBlank(message = "El correo es obligatorio.") @Email(message = "El correo debe ser válido.") String correo,
		@NotBlank(message = "El mensaje es obligatorio.") String mensaje) {
}

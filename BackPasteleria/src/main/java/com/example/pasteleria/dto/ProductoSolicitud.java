package com.example.pasteleria.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Lo que envía un administrador para crear o editar un producto. Sin descuento, vale 0. */
public record ProductoSolicitud(
		@NotBlank(message = "El nombre es obligatorio.") String titulo,
		@NotBlank(message = "La descripción es obligatoria.") String descripcion,
		@NotBlank(message = "La imagen es obligatoria.") String imagen,
		@NotBlank(message = "La categoría es obligatoria.") String categoria,
		@NotNull(message = "El precio es obligatorio.")
		@Positive(message = "El precio debe ser mayor que cero.") Integer precio,
		@Min(value = 0, message = "El descuento debe estar entre 0 y 100.")
		@Max(value = 100, message = "El descuento debe estar entre 0 y 100.") Integer descuento) {

	public ProductoSolicitud {
		descuento = descuento == null ? 0 : descuento;
	}
}

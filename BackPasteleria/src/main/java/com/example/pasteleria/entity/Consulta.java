package com.example.pasteleria.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Mensaje enviado desde el formulario de contacto. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Consulta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Opcional. */
	private String nombre;

	@Column(nullable = false)
	private String correo;

	@Column(length = 2000, nullable = false)
	private String mensaje;

	/** La asigna el servidor al crear la consulta. */
	private Instant fecha;

	/** "pendiente", "en revisión" o "resuelta". */
	private String estado;
}

package com.example.pasteleria.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nombre;

	@Column(nullable = false)
	private String apellido;

	@Column(unique = true, nullable = false)
	private String email;

	/** Cifrada con BCrypt. Nunca se devuelve en el JSON. */
	@Column(nullable = false)
	@JsonIgnore
	private String password;

	/** "admin" o "cliente". */
	private String rol;

	@Column(nullable = false)
	private String direccion;

	private String tipoPropiedad;

	@Column(nullable = false)
	private String region;

	@Column(nullable = false)
	private String comuna;
}

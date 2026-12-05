package com.example.pasteleria.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Las reglas de validación de los DTO de entrada, sin levantar Spring. */
class ValidacionSolicitudesTest {

	private static ValidatorFactory fabrica;
	private static Validator validador;

	@BeforeAll
	static void crear() {
		fabrica = Validation.buildDefaultValidatorFactory();
		validador = fabrica.getValidator();
	}

	@AfterAll
	static void cerrar() {
		fabrica.close();
	}

	private static ProductoSolicitud producto(Integer precio, Integer descuento) {
		return new ProductoSolicitud("Torta", "Rica", "t.jpg", "pasteleria", precio, descuento);
	}

	@Test
	void productoRechazaPrecioCeroYDescuentoFueraDeRango() {
		assertThat(validador.validate(producto(1000, null))).isEmpty();
		assertThat(validador.validate(producto(0, 0))).hasSize(1);
		assertThat(validador.validate(producto(1000, 101))).hasSize(1);
		assertThat(validador.validate(producto(1000, -1))).hasSize(1);
	}
}

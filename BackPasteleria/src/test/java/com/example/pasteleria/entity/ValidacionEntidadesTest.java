package com.example.pasteleria.entity;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Las reglas @NotBlank, @Positive, @Min/@Max y @Email de las entidades, sin levantar Spring. */
class ValidacionEntidadesTest {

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

	private static Producto productoValido() {
		Producto p = new Producto();
		p.setTitulo("Torta");
		p.setDescripcion("Rica");
		p.setImagen("t.jpg");
		p.setCategoria("pasteleria");
		p.setPrecio(1000);
		return p;
	}

	@Test
	void productoRechazaPrecioCeroYDescuentoFueraDeRango() {
		Producto p = productoValido();
		p.setPrecio(0);
		assertThat(validador.validate(p)).hasSize(1);

		p = productoValido();
		p.setDescuento(101);
		assertThat(validador.validate(p)).hasSize(1);

		p.setDescuento(-1);
		assertThat(validador.validate(p)).hasSize(1);
	}
}

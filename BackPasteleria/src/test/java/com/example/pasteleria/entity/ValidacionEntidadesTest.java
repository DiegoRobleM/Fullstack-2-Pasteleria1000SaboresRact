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
	void productoValidoNoTieneErrores() {
		assertThat(validador.validate(productoValido())).isEmpty();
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

	@Test
	void productoRechazaTextosEnBlanco() {
		Producto p = productoValido();
		p.setTitulo(" ");
		p.setImagen("");
		assertThat(validador.validate(p)).hasSize(2);
	}

	@Test
	void usuarioExigeCorreoValidoYClaveDeOchoCaracteres() {
		Usuario u = new Usuario();
		u.setNombre("Ana");
		u.setApellido("P");
		u.setEmail("no-es-correo");
		u.setPassword("corta");
		u.setDireccion("Calle");
		u.setRegion("RM");
		u.setComuna("Ñuñoa");

		assertThat(validador.validate(u)).hasSize(2);

		u.setEmail("ana@correo.cl");
		u.setPassword("12345678");
		assertThat(validador.validate(u)).isEmpty();
	}

	@Test
	void consultaExigeCorreoYMensaje() {
		Consulta c = new Consulta();
		assertThat(validador.validate(c)).hasSize(2);

		c.setCorreo("a@b.cl");
		c.setMensaje("hola");
		assertThat(validador.validate(c)).isEmpty();
	}
}

package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.entity.Consulta;
import com.example.pasteleria.repository.ConsultaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {

	@Mock
	ConsultaRepository repositorio;

	@InjectMocks
	ConsultaService servicio;

	@BeforeEach
	void guardarDevuelveLoRecibido() {
		lenient().when(repositorio.save(any(Consulta.class))).thenAnswer(i -> i.getArgument(0));
	}

	@Test
	void crearNormalizaLosDatosYQuedaPendiente() {
		Consulta c = new Consulta();
		c.setId(50L);
		c.setCorreo("  Ana@Correo.CL ");
		c.setMensaje("  Hola  ");
		c.setNombre("  Ana ");

		Consulta creada = servicio.crear(c);

		assertThat(creada.getId()).isNull();
		assertThat(creada.getCorreo()).isEqualTo("ana@correo.cl");
		assertThat(creada.getMensaje()).isEqualTo("Hola");
		assertThat(creada.getNombre()).isEqualTo("Ana");
		assertThat(creada.getEstado()).isEqualTo("pendiente");
		assertThat(creada.getFecha()).isNotNull();
	}

	@Test
	void crearAceptaNombreNulo() {
		Consulta c = new Consulta();
		c.setCorreo("a@b.cl");
		c.setMensaje("x");

		assertThat(servicio.crear(c).getNombre()).isEmpty();
	}

	@Test
	void cambiarEstadoInvalidoLanza400SinConsultarLaBase() {
		assertThatThrownBy(() -> servicio.cambiarEstado(1L, "inventado"))
				.isInstanceOfSatisfying(ResponseStatusException.class,
						e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
		verify(repositorio, never()).findById(any());
	}

	@Test
	void cambiarEstadoValidoActualiza() {
		Consulta c = new Consulta();
		when(repositorio.findById(1L)).thenReturn(Optional.of(c));

		assertThat(servicio.cambiarEstado(1L, "resuelta").getEstado()).isEqualTo("resuelta");
	}

	@Test
	void eliminarLanza404SiNoExiste() {
		when(repositorio.existsById(1L)).thenReturn(false);

		assertThatThrownBy(() -> servicio.eliminar(1L)).isInstanceOf(ResponseStatusException.class);
		verify(repositorio, never()).deleteById(any());
	}
}

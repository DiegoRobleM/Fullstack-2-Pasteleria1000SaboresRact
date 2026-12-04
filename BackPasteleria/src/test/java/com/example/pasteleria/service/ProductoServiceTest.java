package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.entity.Producto;
import com.example.pasteleria.repository.ProductoRepository;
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
class ProductoServiceTest {

	@Mock
	ProductoRepository repositorio;

	@InjectMocks
	ProductoService servicio;

	private static Producto producto(Long id, String titulo, int precio) {
		Producto p = new Producto();
		p.setId(id);
		p.setTitulo(titulo);
		p.setDescripcion("desc");
		p.setImagen("img.jpg");
		p.setCategoria("pasteleria");
		p.setPrecio(precio);
		return p;
	}

	@BeforeEach
	void guardarDevuelveLoRecibido() {
		org.mockito.Mockito.lenient().when(repositorio.save(any(Producto.class)))
				.thenAnswer(i -> i.getArgument(0));
	}

	@Test
	void crearIgnoraElIdEnviadoPorElCliente() {
		Producto creado = servicio.crear(producto(99L, "Torta", 1000));

		assertThat(creado.getId()).isNull();
	}

	@Test
	void buscarLanza404SiNoExiste() {
		when(repositorio.findById(1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servicio.buscar(1L))
				.isInstanceOfSatisfying(ResponseStatusException.class,
						e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
	}

	@Test
	void actualizarConservaElIdYCopiaLosCampos() {
		when(repositorio.findById(5L)).thenReturn(Optional.of(producto(5L, "Viejo", 500)));
		Producto datos = producto(null, "Nuevo", 800);
		datos.setDescuento(10);

		Producto actualizado = servicio.actualizar(5L, datos);

		assertThat(actualizado.getId()).isEqualTo(5L);
		assertThat(actualizado.getTitulo()).isEqualTo("Nuevo");
		assertThat(actualizado.getPrecio()).isEqualTo(800);
		assertThat(actualizado.getDescuento()).isEqualTo(10);
	}

	@Test
	void eliminarLanza404SiNoExisteYNoBorra() {
		when(repositorio.existsById(7L)).thenReturn(false);

		assertThatThrownBy(() -> servicio.eliminar(7L)).isInstanceOf(ResponseStatusException.class);
		verify(repositorio, never()).deleteById(any());
	}

	@Test
	void eliminarBorraSiExiste() {
		when(repositorio.existsById(7L)).thenReturn(true);

		servicio.eliminar(7L);

		verify(repositorio).deleteById(7L);
	}
}

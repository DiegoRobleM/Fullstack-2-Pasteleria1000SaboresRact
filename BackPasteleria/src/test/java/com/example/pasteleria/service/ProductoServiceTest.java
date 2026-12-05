package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.example.pasteleria.dto.ProductoSolicitud;
import com.example.pasteleria.entity.Producto;
import com.example.pasteleria.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
		lenient().when(repositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
	}

	@Test
	void actualizarConservaElIdYCopiaLosCampos() {
		when(repositorio.findById(5L)).thenReturn(Optional.of(producto(5L, "Viejo", 500)));
		ProductoSolicitud datos = new ProductoSolicitud("Nuevo", "desc", "img.jpg", "pasteleria", 800, 10);

		Producto actualizado = servicio.actualizar(5L, datos);

		assertThat(actualizado.getId()).isEqualTo(5L);
		assertThat(actualizado.getTitulo()).isEqualTo("Nuevo");
		assertThat(actualizado.getPrecio()).isEqualTo(800);
		assertThat(actualizado.getDescuento()).isEqualTo(10);
	}
}

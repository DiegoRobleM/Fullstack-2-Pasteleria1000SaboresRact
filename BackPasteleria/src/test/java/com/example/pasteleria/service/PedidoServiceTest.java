package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.dto.PedidoSolicitud;
import com.example.pasteleria.entity.Pedido;
import com.example.pasteleria.entity.Producto;
import com.example.pasteleria.repository.PedidoRepository;
import com.example.pasteleria.repository.ProductoRepository;
import java.util.List;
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
class PedidoServiceTest {

	@Mock
	PedidoRepository repositorio;

	@Mock
	ProductoRepository productos;

	@InjectMocks
	PedidoService servicio;

	@BeforeEach
	void guardarDevuelveLoRecibido() {
		lenient().when(repositorio.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
	}

	private static Producto producto(long id, String titulo, int precio, int descuento) {
		Producto p = new Producto();
		p.setId(id);
		p.setTitulo(titulo);
		p.setImagen("i.jpg");
		p.setCategoria("pasteleria");
		p.setPrecio(precio);
		p.setDescuento(descuento);
		return p;
	}

	private static PedidoSolicitud solicitud(String entrega, PedidoSolicitud.Item... items) {
		return new PedidoSolicitud(" Ana ", " ANA@Correo.cl ", " Calle 1 ", " Ñuñoa ", " RM ", entrega,
				List.of(items));
	}

	private static void assertEstado(Runnable accion, HttpStatus esperado) {
		assertThatThrownBy(accion::run).isInstanceOfSatisfying(ResponseStatusException.class,
				e -> assertThat(e.getStatusCode()).isEqualTo(esperado));
	}

	@Test
	void crearCalculaMontosConPreciosDeLaBaseYEnvio() {
		when(productos.findById(1L)).thenReturn(Optional.of(producto(1, "Torta", 10000, 10)));
		when(productos.findById(2L)).thenReturn(Optional.of(producto(2, "Pan", 500, 0)));

		Pedido p = servicio.crear(solicitud("domicilio",
				new PedidoSolicitud.Item(1L, 1), new PedidoSolicitud.Item(2L, 4)), null);

		assertThat(p.getSubtotal()).isEqualTo(9000 + 2000);
		assertThat(p.getCostoEntrega()).isEqualTo(3000);
		assertThat(p.getTotal()).isEqualTo(14000);
		assertThat(p.getEstado()).isEqualTo("confirmado");
		assertThat(p.getEntregaNombre()).isEqualTo("Despacho a domicilio");
		assertThat(p.getProductos()).hasSize(2);
	}

	@Test
	void crearRechazaEntregaInvalidaSinTocarLaBase() {
		assertEstado(() -> servicio.crear(solicitud("dron", new PedidoSolicitud.Item(1L, 1)), null),
				HttpStatus.BAD_REQUEST);
		verify(repositorio, never()).save(any());
	}

	@Test
	void crearRechazaProductoInexistente() {
		when(productos.findById(9L)).thenReturn(Optional.empty());

		assertEstado(() -> servicio.crear(solicitud("retiro", new PedidoSolicitud.Item(9L, 1)), null),
				HttpStatus.BAD_REQUEST);
		verify(repositorio, never()).save(any());
	}
}

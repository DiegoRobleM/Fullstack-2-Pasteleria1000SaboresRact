package com.example.pasteleria.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.pasteleria.dto.ResumenVentas;
import com.example.pasteleria.entity.DetallePedido;
import com.example.pasteleria.entity.Pedido;
import java.util.List;
import org.junit.jupiter.api.Test;

class VentasTest {

	private static DetallePedido detalle(long id, String titulo, int precioFinal, int cantidad) {
		DetallePedido d = new DetallePedido();
		d.setProductoId(id);
		d.setTitulo(titulo);
		d.setPrecioFinal(precioFinal);
		d.setCantidad(cantidad);
		return d;
	}

	private static Pedido pedido(String estado, int total, DetallePedido... detalles) {
		Pedido p = new Pedido();
		p.setEstado(estado);
		p.setTotal(total);
		p.getProductos().addAll(List.of(detalles));
		return p;
	}

	@Test
	void sinPedidosTodoVaEnCero() {
		ResumenVentas r = Ventas.resumir(List.of());
		assertThat(r.ingresos()).isZero();
		assertThat(r.pedidos()).isZero();
		assertThat(r.ticketPromedio()).isZero();
		assertThat(r.unidadesVendidas()).isZero();
		assertThat(r.ranking()).isEmpty();
		assertThat(r.ultimasVentas()).isEmpty();
	}

	@Test
	void excluyeCanceladosYCalculaTicketPromedio() {
		Pedido a = pedido("confirmado", 5000, detalle(1, "Pan", 1000, 2));
		Pedido b = pedido("entregado", 2001, detalle(2, "Torta", 2001, 1));
		Pedido cancelado = pedido("cancelado", 99999, detalle(1, "Pan", 1000, 50));

		ResumenVentas r = Ventas.resumir(List.of(a, cancelado, b));

		assertThat(r.pedidos()).isEqualTo(2);
		assertThat(r.ingresos()).isEqualTo(7001);
		assertThat(r.ticketPromedio()).isEqualTo(3501); // 3500,5 redondea hacia arriba
		assertThat(r.unidadesVendidas()).isEqualTo(3);
		assertThat(r.ultimasVentas()).containsExactly(a, b);
	}

	@Test
	void rankingSumaProductosRepetidosYOrdenaPorUnidades() {
		Pedido a = pedido("confirmado", 0, detalle(1, "Pan", 1000, 1), detalle(2, "Torta", 9000, 2));
		Pedido b = pedido("confirmado", 0, detalle(1, "Pan", 1000, 4));

		List<ResumenVentas.ProductoVendido> ranking = Ventas.resumir(List.of(a, b)).ranking();

		assertThat(ranking).containsExactly(
				new ResumenVentas.ProductoVendido(1L, "Pan", 5, 5000),
				new ResumenVentas.ProductoVendido(2L, "Torta", 2, 18000));
	}

	@Test
	void empateDeUnidadesSeDesempataPorIngresos() {
		Pedido a = pedido("confirmado", 0, detalle(1, "Barato", 100, 3), detalle(2, "Caro", 900, 3));

		assertThat(Ventas.resumir(List.of(a)).ranking()).extracting(ResumenVentas.ProductoVendido::titulo)
				.containsExactly("Caro", "Barato");
	}

	@Test
	void ultimasVentasSonMaximoCinco() {
		List<Pedido> siete = java.util.stream.IntStream.range(0, 7)
				.mapToObj(i -> pedido("confirmado", 100)).toList();

		assertThat(Ventas.resumir(siete).ultimasVentas()).hasSize(5);
	}
}

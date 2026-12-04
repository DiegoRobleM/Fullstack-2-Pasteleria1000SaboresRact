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

}

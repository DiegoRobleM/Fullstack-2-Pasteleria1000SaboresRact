package com.example.pasteleria.model;

import com.example.pasteleria.dto.ResumenVentas;
import com.example.pasteleria.entity.DetallePedido;
import com.example.pasteleria.entity.Pedido;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Cálculo del panel de ventas (RF-15) a partir de una lista de pedidos. */
public final class Ventas {

	private Ventas() {
	}

	/**
	 * Excluye pedidos cancelados. Ticket promedio = ingresos / pedidos, redondeado al peso;
	 * sin pedidos todo vale cero. Se espera la lista con el pedido más reciente primero.
	 */
	public static ResumenVentas resumir(List<Pedido> pedidos) {
		List<Pedido> validos = pedidos.stream().filter(p -> !"cancelado".equals(p.getEstado())).toList();
		long ingresos = validos.stream().mapToLong(Pedido::getTotal).sum();
		int unidades = 0;
		Map<Long, ResumenVentas.ProductoVendido> porProducto = new LinkedHashMap<>();
		for (Pedido pedido : validos) {
			for (DetallePedido d : pedido.getProductos()) {
				unidades += d.getCantidad();
				long monto = (long) d.getPrecioFinal() * d.getCantidad();
				porProducto.merge(d.getProductoId(),
						new ResumenVentas.ProductoVendido(d.getProductoId(), d.getTitulo(), d.getCantidad(), monto),
						(a, b) -> new ResumenVentas.ProductoVendido(a.productoId(), a.titulo(),
								a.unidades() + b.unidades(), a.ingresos() + b.ingresos()));
			}
		}
		List<ResumenVentas.ProductoVendido> ranking = porProducto.values().stream()
				.sorted(Comparator.comparingInt(ResumenVentas.ProductoVendido::unidades).reversed()
						.thenComparing(Comparator.comparingLong(ResumenVentas.ProductoVendido::ingresos).reversed()))
				.toList();
		long ticket = validos.isEmpty() ? 0 : Math.round((double) ingresos / validos.size());
		return new ResumenVentas(ingresos, validos.size(), ticket, unidades, ranking,
				validos.stream().limit(5).toList());
	}
}

package com.example.pasteleria.model;

import java.util.Map;

/** Opción de entrega de un pedido. Mismas opciones que el front (services/pedidos.js). */
public record Entrega(String nombre, int costo) {

	private static final Map<String, Entrega> OPCIONES = Map.of(
			"domicilio", new Entrega("Despacho a domicilio", 3000),
			"retiro", new Entrega("Retiro en tienda", 0));

	/** La opción pedida, o null si la clave no existe. */
	public static Entrega de(String clave) {
		return clave == null ? null : OPCIONES.get(clave); // Map.of lanza NPE con null
	}
}

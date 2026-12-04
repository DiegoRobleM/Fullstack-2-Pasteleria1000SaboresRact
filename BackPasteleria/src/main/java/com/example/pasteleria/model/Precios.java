package com.example.pasteleria.model;

/** Reglas de precio sin dependencias de Spring ni de la base de datos. */
public final class Precios {

	private Precios() {
	}

	/** Igual que precioFinal() del front: precio con descuento (0-100), redondeado al peso. */
	public static int precioFinal(int precio, int descuento) {
		int d = Math.min(100, Math.max(0, descuento));
		return (int) Math.round(precio * (1 - d / 100.0));
	}
}

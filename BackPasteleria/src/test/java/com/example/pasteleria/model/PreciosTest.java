package com.example.pasteleria.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PreciosTest {

	@Test
	void aplicaElDescuentoRedondeaYAcotaElRango() {
		assertThat(Precios.precioFinal(25000, 0)).isEqualTo(25000);
		assertThat(Precios.precioFinal(2200, 33)).isEqualTo(1474);
		assertThat(Precios.precioFinal(1000, 150)).isZero();
		assertThat(Precios.precioFinal(1000, -20)).isEqualTo(1000);
	}
}

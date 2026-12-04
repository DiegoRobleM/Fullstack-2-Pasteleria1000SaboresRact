package com.example.pasteleria.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EntregaTest {

	@Test
	void domicilioCuestaTresMilPesos() {
		assertThat(Entrega.de("domicilio")).isEqualTo(new Entrega("Despacho a domicilio", 3000));
	}

	@Test
	void retiroEsGratis() {
		assertThat(Entrega.de("retiro").costo()).isZero();
	}

	@Test
	void claveDesconocidaDevuelveNull() {
		assertThat(Entrega.de("dron")).isNull();
		assertThat(Entrega.de(null)).isNull();
	}
}

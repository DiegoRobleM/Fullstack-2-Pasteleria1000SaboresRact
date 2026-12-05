package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.dto.LoginSolicitud;
import com.example.pasteleria.dto.RegistroSolicitud;
import com.example.pasteleria.dto.UsuarioSolicitud;
import com.example.pasteleria.entity.Usuario;
import com.example.pasteleria.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

	@Mock
	UsuarioRepository repositorio;

	@Mock
	PasswordEncoder cifrador;

	@Mock
	TokenService tokens;

	@InjectMocks
	UsuarioService servicio;

	@BeforeEach
	void guardarDevuelveLoRecibido() {
		lenient().when(repositorio.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
		lenient().when(cifrador.encode(any())).thenAnswer(i -> "hash:" + i.getArgument(0));
	}

	private static Usuario usuario(String email, String rol) {
		Usuario u = new Usuario();
		u.setNombre("Ana");
		u.setApellido("Pérez");
		u.setEmail(email);
		u.setPassword("secreto123");
		u.setRol(rol);
		return u;
	}

	private static RegistroSolicitud registro(String email) {
		return new RegistroSolicitud("Ana", "Pérez", email, "secreto123", "Calle 1", "Casa", "metropolitana", "santiago");
	}

	private static void assertEstado(Runnable accion, HttpStatus esperado) {
		assertThatThrownBy(accion::run).isInstanceOfSatisfying(ResponseStatusException.class,
				e -> assertThat(e.getStatusCode()).isEqualTo(esperado));
	}

	@Test
	void registrarNuncaCreaAdministradoresYCifraLaClave() {
		Usuario guardado = servicio.registrar(registro("  Ana@Correo.CL "));

		assertThat(guardado.getRol()).isEqualTo("cliente");
		assertThat(guardado.getEmail()).isEqualTo("ana@correo.cl");
		assertThat(guardado.getPassword()).isEqualTo("hash:secreto123");
	}

	@Test
	void registrarConCorreoExistenteLanza409() {
		when(repositorio.existsByEmail("ana@correo.cl")).thenReturn(true);

		assertEstado(() -> servicio.registrar(registro("ana@correo.cl")), HttpStatus.CONFLICT);
		verify(repositorio, never()).save(any());
	}

	@Test
	void actualizarSinClaveConservaLaActual() {
		when(repositorio.findById(1L)).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));

		Usuario editado = servicio.actualizar(1L, new UsuarioSolicitud("Ana María", "Pérez", "ana@correo.cl", null,
				"admin", "Calle 1", "Casa", "metropolitana", "santiago"));

		assertThat(editado.getNombre()).isEqualTo("Ana María");
		assertThat(editado.getRol()).isEqualTo("admin");
		assertThat(editado.getPassword()).isEqualTo("secreto123");
	}

	@Test
	void loginConClaveIncorrectaLanza401() {
		when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));
		when(cifrador.matches(any(), any())).thenReturn(false);

		assertEstado(() -> servicio.login(new LoginSolicitud("ana@correo.cl", "mala")), HttpStatus.UNAUTHORIZED);
	}
}

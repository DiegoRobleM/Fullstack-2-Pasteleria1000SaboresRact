package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.dto.LoginSolicitud;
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

	private static void assertEstado(Runnable accion, HttpStatus esperado) {
		assertThatThrownBy(accion::run).isInstanceOfSatisfying(ResponseStatusException.class,
				e -> assertThat(e.getStatusCode()).isEqualTo(esperado));
	}

	@Test
	void registrarNuncaCreaAdministradoresYCifraLaClave() {
		Usuario u = usuario("  Ana@Correo.CL ", "admin");
		u.setId(77L);

		Usuario guardado = servicio.registrar(u);

		assertThat(guardado.getId()).isNull();
		assertThat(guardado.getRol()).isEqualTo("cliente");
		assertThat(guardado.getEmail()).isEqualTo("ana@correo.cl");
		assertThat(guardado.getPassword()).isEqualTo("hash:secreto123");
	}

	@Test
	void registrarConCorreoExistenteLanza409() {
		when(repositorio.existsByEmail("ana@correo.cl")).thenReturn(true);

		assertEstado(() -> servicio.registrar(usuario("ana@correo.cl", null)), HttpStatus.CONFLICT);
		verify(repositorio, never()).save(any());
	}

	@Test
	void loginConClaveIncorrectaLanza401() {
		when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));
		when(cifrador.matches(any(), any())).thenReturn(false);

		assertEstado(() -> servicio.login(new LoginSolicitud("ana@correo.cl", "mala")), HttpStatus.UNAUTHORIZED);
	}
}

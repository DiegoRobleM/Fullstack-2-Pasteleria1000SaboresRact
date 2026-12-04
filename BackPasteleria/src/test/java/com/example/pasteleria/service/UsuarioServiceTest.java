package com.example.pasteleria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.pasteleria.dto.LoginRespuesta;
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
	void loginCorrectoDevuelveTokenYUsuario() {
		Usuario u = usuario("ana@correo.cl", "cliente");
		when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(u));
		when(cifrador.matches("secreto123", "secreto123")).thenReturn(true);
		when(tokens.generar(u)).thenReturn("jwt");

		LoginRespuesta r = servicio.login(new LoginSolicitud(" ANA@correo.cl ", "secreto123"));

		assertThat(r.token()).isEqualTo("jwt");
		assertThat(r.usuario()).isSameAs(u);
	}

	@Test
	void loginConClaveIncorrectaLanza401() {
		when(repositorio.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));
		when(cifrador.matches(any(), any())).thenReturn(false);

		assertEstado(() -> servicio.login(new LoginSolicitud("ana@correo.cl", "mala")), HttpStatus.UNAUTHORIZED);
	}

	@Test
	void loginConCorreoDesconocidoLanza401() {
		when(repositorio.findByEmail("x@x.cl")).thenReturn(Optional.empty());

		assertEstado(() -> servicio.login(new LoginSolicitud("x@x.cl", "abc")), HttpStatus.UNAUTHORIZED);
	}

	@Test
	void actualizarConCorreoAjenoLanza409() {
		when(repositorio.findById(1L)).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));
		when(repositorio.existsByEmail("otro@correo.cl")).thenReturn(true);

		assertEstado(() -> servicio.actualizar(1L, usuario("otro@correo.cl", "cliente")), HttpStatus.CONFLICT);
	}

	@Test
	void actualizarIgnoraUnRolInvalidoYPermiteConservarElCorreo() {
		when(repositorio.findById(1L)).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));

		Usuario actualizado = servicio.actualizar(1L, usuario(" ANA@correo.cl ", "superadmin"));

		assertThat(actualizado.getRol()).isEqualTo("cliente");
		assertThat(actualizado.getEmail()).isEqualTo("ana@correo.cl");
		verify(repositorio, never()).existsByEmail(any());
	}

	@Test
	void actualizarPermiteCambiarRolAAdmin() {
		when(repositorio.findById(1L)).thenReturn(Optional.of(usuario("ana@correo.cl", "cliente")));

		assertThat(servicio.actualizar(1L, usuario("ana@correo.cl", "admin")).getRol()).isEqualTo("admin");
	}
}

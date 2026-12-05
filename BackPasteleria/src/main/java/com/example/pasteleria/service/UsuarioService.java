package com.example.pasteleria.service;

import com.example.pasteleria.dto.LoginRespuesta;
import com.example.pasteleria.dto.LoginSolicitud;
import com.example.pasteleria.dto.RegistroSolicitud;
import com.example.pasteleria.dto.UsuarioSolicitud;
import com.example.pasteleria.entity.Usuario;
import com.example.pasteleria.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

	private final UsuarioRepository repositorio;
	private final PasswordEncoder cifrador;
	private final TokenService tokens;

	/** Crea una cuenta de cliente. Responde 409 si el correo ya existe. */
	@Transactional
	public Usuario registrar(RegistroSolicitud solicitud) {
		String email = solicitud.email().trim().toLowerCase();
		if (repositorio.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta asociada a ese correo.");
		}
		Usuario usuario = new Usuario();
		usuario.setNombre(solicitud.nombre());
		usuario.setApellido(solicitud.apellido());
		usuario.setEmail(email);
		usuario.setPassword(cifrador.encode(solicitud.password()));
		usuario.setRol("cliente"); // El registro público nunca crea administradores.
		usuario.setDireccion(solicitud.direccion());
		usuario.setTipoPropiedad(solicitud.tipoPropiedad());
		usuario.setRegion(solicitud.region());
		usuario.setComuna(solicitud.comuna());
		return repositorio.save(usuario);
	}

	/** Valida correo y contraseña y devuelve un token. Responde 401 si no coinciden. */
	@Transactional(readOnly = true)
	public LoginRespuesta login(LoginSolicitud solicitud) {
		Usuario usuario = repositorio.findByEmail(solicitud.email().trim().toLowerCase())
				.filter(u -> cifrador.matches(solicitud.password(), u.getPassword()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
						"El correo o la contraseña son incorrectos."));
		return new LoginRespuesta(tokens.generar(usuario), usuario);
	}

	/**
	 * Entrega un token nuevo a partir de uno vigente. Lee el usuario desde la base
	 * de datos, así un cambio de rol se refleja y una cuenta eliminada no se renueva (401).
	 */
	@Transactional(readOnly = true)
	public LoginRespuesta renovar(Jwt actual) {
		Usuario usuario = repositorio.findByEmail(actual.getSubject())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
						"La cuenta ya no existe. Inicia sesión nuevamente."));
		return new LoginRespuesta(tokens.renovar(usuario, actual), usuario);
	}

	@Transactional(readOnly = true)
	public List<Usuario> listar() {
		return repositorio.findAll();
	}

	@Transactional(readOnly = true)
	public Usuario buscar(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
	}

	/**
	 * Edita un usuario conservando su ID, y su contraseña si no viene una nueva.
	 * 404 si no existe, 409 si el correo nuevo ya está en uso.
	 */
	@Transactional
	public Usuario actualizar(Long id, UsuarioSolicitud datos) {
		Usuario usuario = buscar(id);
		String email = datos.email().trim().toLowerCase();
		if (!email.equals(usuario.getEmail()) && repositorio.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta asociada a ese correo.");
		}
		usuario.setNombre(datos.nombre());
		usuario.setApellido(datos.apellido());
		usuario.setEmail(email);
		if (datos.password() != null) {
			usuario.setPassword(cifrador.encode(datos.password()));
		}
		if ("admin".equals(datos.rol()) || "cliente".equals(datos.rol())) {
			usuario.setRol(datos.rol());
		}
		usuario.setDireccion(datos.direccion());
		usuario.setTipoPropiedad(datos.tipoPropiedad());
		usuario.setRegion(datos.region());
		usuario.setComuna(datos.comuna());
		return repositorio.save(usuario);
	}

	@Transactional
	public void eliminar(Long id) {
		if (!repositorio.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
		}
		repositorio.deleteById(id);
	}
}

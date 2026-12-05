package com.example.pasteleria.service;

import com.example.pasteleria.dto.ProductoSolicitud;
import com.example.pasteleria.entity.Producto;
import com.example.pasteleria.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductoService {

	private final ProductoRepository repositorio;

	/** Guarda un producto nuevo. El ID siempre lo genera la base de datos. */
	@Transactional
	public Producto crear(ProductoSolicitud solicitud) {
		return repositorio.save(copiar(solicitud, new Producto()));
	}

	/** Devuelve todos los productos guardados. */
	@Transactional(readOnly = true)
	public List<Producto> listar() {
		return repositorio.findAll();
	}

	/** Busca un producto por ID. Responde 404 si no existe. */
	@Transactional(readOnly = true)
	public Producto buscar(Long id) {
		return repositorio.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
	}

	/** Edita un producto conservando su ID. Responde 404 si no existe. */
	@Transactional
	public Producto actualizar(Long id, ProductoSolicitud solicitud) {
		return repositorio.save(copiar(solicitud, buscar(id)));
	}

	private static Producto copiar(ProductoSolicitud solicitud, Producto producto) {
		producto.setTitulo(solicitud.titulo());
		producto.setDescripcion(solicitud.descripcion());
		producto.setImagen(solicitud.imagen());
		producto.setCategoria(solicitud.categoria());
		producto.setPrecio(solicitud.precio());
		producto.setDescuento(solicitud.descuento());
		return producto;
	}

	/** Elimina un producto. Responde 404 si no existe. */
	@Transactional
	public void eliminar(Long id) {
		if (!repositorio.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado.");
		}
		repositorio.deleteById(id);
	}
}

import { validarProducto } from "../model/producto.js";
import { pedirApi } from "./api.js";

// Ver es público; crear, editar y eliminar requieren token de administrador.
export function obtenerProductos() {
  return pedirApi("/productos");
}

// El ID lo genera la base de datos.
export function crearProducto(datos) {
  return pedirApi("/productos", {
    metodo: "POST",
    cuerpo: validarProducto(datos),
  });
}

export function editarProducto(id, datos) {
  return pedirApi(`/productos/${id}`, {
    metodo: "PUT",
    cuerpo: validarProducto(datos),
  });
}

export function eliminarProducto(id) {
  return pedirApi(`/productos/${id}`, { metodo: "DELETE" });
}

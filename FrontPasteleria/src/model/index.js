// Lógica de dominio pura (sin React, fetch ni localStorage). Los módulos de
// origen no se mueven: aquí solo se reúnen para importarlos y probarlos juntos.
export { validarProducto } from "./producto.js";
export { precioFinal, totalCarrito } from "../utils/precios.js";
export {
  normalizarCarrito,
  agregarAlCarrito,
  cambiarCantidadCarrito,
} from "../services/carrito.js";
export { formatearPrecio } from "../utils/formatoPrecio.js";
export { rutaImagen } from "../utils/rutaImagen.js";
export { categorias, nombreCategoria } from "../data/categorias.js";
export { productosIniciales } from "../data/productos.js";

import test from "node:test";
import assert from "node:assert/strict";
import {
  validarProducto,
  rutaImagen,
  nombreCategoria,
  productosIniciales,
} from "../../src/model/index.js";

const valido = {
  titulo: " Torta ",
  descripcion: " Rica ",
  imagen: " /img/t.jpg ",
  categoria: "pasteleria",
  precio: "1500",
};

test("validarProducto limpia espacios y completa descuento 0", () => {
  assert.deepEqual(validarProducto(valido), {
    titulo: "Torta",
    descripcion: "Rica",
    imagen: "/img/t.jpg",
    categoria: "pasteleria",
    precio: 1500,
    descuento: 0,
  });
});
test("validarProducto exige textos", () => {
  for (const campo of ["titulo", "descripcion", "imagen"])
    assert.throws(() => validarProducto({ ...valido, [campo]: "  " }), /Completa/);
});
test("validarProducto exige categoría existente", () => {
  assert.throws(() => validarProducto({ ...valido, categoria: "x" }), /categoría/);
});
test("validarProducto exige precio entero positivo", () => {
  for (const precio of [0, -5, 10.5, "abc", undefined])
    assert.throws(() => validarProducto({ ...valido, precio }), /precio/);
});
test("validarProducto acota el descuento a 0-100", () => {
  assert.equal(validarProducto({ ...valido, descuento: 100 }).descuento, 100);
  for (const descuento of [-1, 101, "x"])
    assert.throws(() => validarProducto({ ...valido, descuento }), /descuento/);
});
test("rutaImagen normaliza rutas relativas y respeta absolutas", () => {
  assert.equal(rutaImagen("../Pasteleria/img/a.jpg"), "/Pasteleria/img/a.jpg");
  assert.equal(rutaImagen("./x.jpg"), "/x.jpg");
  assert.equal(rutaImagen("/x.jpg"), "/x.jpg");
  assert.equal(rutaImagen("https://a.cl/x.jpg"), "https://a.cl/x.jpg");
  assert.equal(rutaImagen(""), "");
});
test("nombreCategoria devuelve el nombre o 'Producto'", () => {
  assert.equal(nombreCategoria("panaderia"), "Panadería");
  assert.equal(nombreCategoria("zzz"), "Producto");
});
test("productosIniciales: 12 productos con ids únicos y categoría válida", () => {
  assert.equal(productosIniciales.length, 12);
  assert.equal(new Set(productosIniciales.map((p) => p.id)).size, 12);
  for (const p of productosIniciales) {
    assert.ok(p.precio > 0 && p.descuento === 0);
    assert.notEqual(nombreCategoria(p.categoria), "Producto");
  }
});

import test from "node:test";
import assert from "node:assert/strict";
import { validarProducto } from "../../src/model/producto.js";
import { rutaImagen } from "../../src/utils/rutaImagen.js";

const valido = {
  titulo: " Torta ",
  descripcion: " Rica ",
  imagen: " /img/t.jpg ",
  categoria: "pasteleria",
  precio: "1500",
};

test("validarProducto limpia espacios y completa el descuento en 0", () => {
  assert.deepEqual(validarProducto(valido), {
    titulo: "Torta",
    descripcion: "Rica",
    imagen: "/img/t.jpg",
    categoria: "pasteleria",
    precio: 1500,
    descuento: 0,
  });
});
test("validarProducto rechaza textos vacíos, categoría, precio y descuento inválidos", () => {
  assert.throws(() => validarProducto({ ...valido, titulo: " " }), /Completa/);
  assert.throws(() => validarProducto({ ...valido, categoria: "x" }), /categoría/);
  for (const precio of [0, 10.5, "abc"])
    assert.throws(() => validarProducto({ ...valido, precio }), /precio/);
  for (const descuento of [-1, 101])
    assert.throws(() => validarProducto({ ...valido, descuento }), /descuento/);
});
test("rutaImagen normaliza rutas relativas y respeta absolutas", () => {
  assert.equal(rutaImagen("../Pasteleria/img/a.jpg"), "/Pasteleria/img/a.jpg");
  assert.equal(rutaImagen("/x.jpg"), "/x.jpg");
  assert.equal(rutaImagen("https://a.cl/x.jpg"), "https://a.cl/x.jpg");
});

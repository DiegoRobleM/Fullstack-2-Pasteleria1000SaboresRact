import test from "node:test";
import assert from "node:assert/strict";
import { precioFinal, totalCarrito, formatearPrecio } from "../../src/model/index.js";

test("precioFinal sin descuento devuelve el precio", () => {
  assert.equal(precioFinal({ precio: 25000 }), 25000);
});
test("precioFinal aplica el descuento y redondea", () => {
  assert.equal(precioFinal({ precio: 25000, descuento: 10 }), 22500);
  assert.equal(precioFinal({ precio: 2200, descuento: 33 }), 1474);
});
test("precioFinal acota el descuento entre 0 y 100", () => {
  assert.equal(precioFinal({ precio: 1000, descuento: 150 }), 0);
  assert.equal(precioFinal({ precio: 1000, descuento: -20 }), 1000);
  assert.equal(precioFinal({ precio: 1000, descuento: "abc" }), 1000);
});
test("totalCarrito suma precio final por cantidad", () => {
  const carrito = [
    { precio: 1000, descuento: 50, cantidad: 2 },
    { precio: 500, cantidad: 3 },
  ];
  assert.equal(totalCarrito(carrito), 2500);
  assert.equal(totalCarrito([]), 0);
});
test("formatearPrecio usa separador de miles chileno", () => {
  assert.equal(formatearPrecio(25000), "$25.000");
  assert.equal(formatearPrecio("2500"), "$2.500");
});

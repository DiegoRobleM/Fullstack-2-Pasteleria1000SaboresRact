import test from "node:test";
import assert from "node:assert/strict";
import { precioFinal, totalCarrito } from "../../src/model/precios.js";

test("precioFinal aplica el descuento, redondea y acota entre 0 y 100", () => {
  assert.equal(precioFinal({ precio: 25000 }), 25000);
  assert.equal(precioFinal({ precio: 2200, descuento: 33 }), 1474);
  assert.equal(precioFinal({ precio: 1000, descuento: 150 }), 0);
  assert.equal(precioFinal({ precio: 1000, descuento: -20 }), 1000);
});
test("totalCarrito suma precio final por cantidad", () => {
  const carrito = [
    { precio: 1000, descuento: 50, cantidad: 2 },
    { precio: 500, cantidad: 3 },
  ];
  assert.equal(totalCarrito(carrito), 2500);
  assert.equal(totalCarrito([]), 0);
});

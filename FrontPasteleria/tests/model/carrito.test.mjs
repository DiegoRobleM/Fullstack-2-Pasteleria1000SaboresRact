import test from "node:test";
import assert from "node:assert/strict";
import { agregarAlCarrito, cambiarCantidadCarrito } from "../../src/model/carrito.js";

const a = { id: 1, titulo: "A", precio: 100 };

test("agregarAlCarrito suma cantidades sin mutar y rechaza cantidades inválidas", () => {
  const original = [{ ...a, cantidad: 1 }];
  assert.equal(agregarAlCarrito(original, a, 2)[0].cantidad, 3);
  assert.equal(original[0].cantidad, 1);
  for (const c of [0, -1, 1.5, NaN])
    assert.throws(() => agregarAlCarrito([], a, c), /entero mayor que cero/);
});
test("cambiarCantidadCarrito elimina el producto al llegar a 0", () => {
  const carrito = [{ ...a, cantidad: 1 }];
  assert.equal(cambiarCantidadCarrito(carrito, 1, 2)[0].cantidad, 3);
  assert.deepEqual(cambiarCantidadCarrito(carrito, 1, -1), []);
});

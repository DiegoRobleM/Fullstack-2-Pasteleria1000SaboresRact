import test from "node:test";
import assert from "node:assert/strict";
import {
  agregarAlCarrito,
  cambiarCantidadCarrito,
  normalizarCarrito,
} from "../../src/model/index.js";

const a = { id: 1, titulo: "A", precio: 100 };
const b = { id: 2, titulo: "B", precio: 200 };

test("agregarAlCarrito agrega un producto nuevo con cantidad 1", () => {
  assert.deepEqual(agregarAlCarrito([], a), [{ ...a, cantidad: 1 }]);
});
test("agregarAlCarrito suma cantidad si ya existe y no muta el original", () => {
  const original = [{ ...a, cantidad: 1 }];
  const nuevo = agregarAlCarrito(original, a, 2);
  assert.equal(nuevo[0].cantidad, 3);
  assert.equal(original[0].cantidad, 1);
});
test("agregarAlCarrito rechaza cantidades inválidas", () => {
  for (const c of [0, -1, 1.5, NaN, "2"])
    assert.throws(() => agregarAlCarrito([], a, c), /entero mayor que cero/);
});
test("agregarAlCarrito rechaza desbordar el entero seguro", () => {
  assert.throws(
    () => agregarAlCarrito([{ ...a, cantidad: Number.MAX_SAFE_INTEGER }], a),
    /demasiado grande/,
  );
});
test("cambiarCantidadCarrito suma, resta y elimina al llegar a 0", () => {
  const carrito = [{ ...a, cantidad: 2 }, { ...b, cantidad: 1 }];
  assert.equal(cambiarCantidadCarrito(carrito, 1, 1)[0].cantidad, 3);
  assert.deepEqual(cambiarCantidadCarrito(carrito, 2, -1).map((p) => p.id), [1]);
});
test("normalizarCarrito descarta entradas inválidas y fusiona duplicadas", () => {
  const datos = [
    { id: 1, cantidad: 1 },
    { id: 1, cantidad: 2 },
    { id: 99, cantidad: 1 },
    { id: 2, cantidad: 0 },
    { id: 2, cantidad: "x" },
    null,
  ];
  assert.deepEqual(normalizarCarrito(datos, [a, b]), [{ ...a, cantidad: 3 }]);
});

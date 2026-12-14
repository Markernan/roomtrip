const test = require('node:test');
const assert = require('node:assert');
const { avisosPorCambio } = require('../avisos');

const reserva = {
  hotelId: 'h1', hotelNombre: 'Hotel Uno', clienteId: 'c1', clienteNombre: 'Ana', habitacionTipo: 'Suite',
  montoTotal: 600,
};

test('al pedir el checkout se avisa al hotel', () => {
  const [aviso] = avisosPorCambio(reserva, { ...reserva, estadoCheckout: 'PENDIENTE' }, 'r1');
  assert.deepStrictEqual(aviso.destino, { hotelId: 'h1' });
  assert.strictEqual(aviso.datos.tipo, 'CHECKOUT');
  assert.strictEqual(aviso.datos.huesped, 'Ana');
});

test('al procesar el cobro se avisa al cliente con el monto cobrado', () => {
  const antes = { ...reserva, estadoCheckout: 'PENDIENTE' };
  const [aviso] = avisosPorCambio(antes, { ...antes, estadoCheckout: 'PROCESADO', montoCobrado: 750 }, 'r1');
  assert.deepStrictEqual(aviso.destino, { uid: 'c1' });
  assert.strictEqual(aviso.datos.monto, '750');
});

test('otros cambios no avisan', () => {
  const antes = { ...reserva, estadoCheckout: 'PENDIENTE' };
  assert.deepStrictEqual(avisosPorCambio(antes, { ...antes, taxiSolicitado: true }, 'r1'), []);
  assert.deepStrictEqual(avisosPorCambio(reserva, { ...reserva }, 'r1'), []);
});

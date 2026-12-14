/**
 * Decide qué avisos corresponden a un cambio en reservas/{id}. Lógica pura para poder probarla sin Firebase.
 * - El cliente pide el checkout (estadoCheckout pasa a PENDIENTE): aviso a los administradores del hotel.
 * - El hotel procesa el cobro (pasa a PROCESADO): aviso al cliente con el monto cobrado.
 */
function avisosPorCambio(antes, despues, reservaId) {
  if (!despues) return [];
  const previo = antes ? antes.estadoCheckout : undefined;
  if (previo === despues.estadoCheckout) return [];

  if (despues.estadoCheckout === 'PENDIENTE') {
    return [{
      destino: { hotelId: despues.hotelId },
      datos: {
        tipo: 'CHECKOUT',
        reservaId,
        huesped: String(despues.clienteNombre || ''),
        habitacion: String(despues.habitacionTipo || ''),
      },
    }];
  }
  if (despues.estadoCheckout === 'PROCESADO') {
    return [{
      destino: { uid: despues.clienteId },
      datos: {
        tipo: 'COBRO',
        reservaId,
        hotel: String(despues.hotelNombre || ''),
        monto: String(despues.montoCobrado != null ? despues.montoCobrado : despues.montoTotal || 0),
      },
    }];
  }
  return [];
}

module.exports = { avisosPorCambio };

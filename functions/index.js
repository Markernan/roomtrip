const { onDocumentUpdated } = require('firebase-functions/v2/firestore');
const { initializeApp } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const { getMessaging } = require('firebase-admin/messaging');
const { avisosPorCambio } = require('./avisos');

initializeApp();

/** Envía por FCM los avisos de checkout (admin) y de cobro (cliente), aunque la app esté cerrada. */
exports.avisosDeReserva = onDocumentUpdated(
  { document: 'reservas/{reservaId}', region: 'us-central1' },
  async (event) => {
    const avisos = avisosPorCambio(event.data.before.data(), event.data.after.data(), event.params.reservaId);
    const usuarios = getFirestore().collection('usuarios');

    for (const aviso of avisos) {
      let perfiles = [];
      if (aviso.destino.uid) {
        const doc = await usuarios.doc(aviso.destino.uid).get();
        if (doc.exists) perfiles = [doc];
      } else if (aviso.destino.hotelId) {
        const q = await usuarios.where('hotelId', '==', aviso.destino.hotelId).get();
        perfiles = q.docs.filter((d) => d.get('rol') === 'ADMIN_HOTEL');
      }
      for (const perfil of perfiles) {
        const token = perfil.get('fcmToken');
        if (!token) continue;
        try {
          await getMessaging().send({
            token,
            data: { ...aviso.datos, uid: perfil.id },
            android: { priority: 'high' },
          });
        } catch (error) {
          // Token vencido (cierre de sesión o app desinstalada): se limpia y se sigue
          console.warn('No se pudo avisar a', perfil.id, error.code || error.message);
        }
      }
    }
  },
);

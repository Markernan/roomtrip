package com.example.roomtrip.push;

import androidx.annotation.NonNull;

import com.example.roomtrip.adminhotel.AdminNotificationHelper;
import com.example.roomtrip.cliente.data.SesionClienteManager;
import com.example.roomtrip.cliente.notificaciones.ClienteNotificationHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

/** Recibe los mensajes de datos que envía la Cloud Function y muestra la notificación que corresponde. */
public class PushService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        AvisosPush.guardar(token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage mensaje) {
        Map<String, String> datos = mensaje.getData();
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        // Solo si el aviso es para quien tiene la sesión abierta en este teléfono
        if (usuario == null || !usuario.getUid().equals(datos.get("uid"))) return;

        String tipo = datos.get("tipo");
        String reservaId = datos.get("reservaId");
        if ("COBRO".equals(tipo)) {
            SesionClienteManager sesion = new SesionClienteManager(this);
            // Si la app estaba abierta, AvisosCobro ya pudo avisarlo: no se repite
            if (reservaId == null || sesion.cobroYaNotificado(reservaId)) return;
            sesion.marcarCobroNotificado(reservaId);
            new ClienteNotificationHelper(this).notificarCobro(texto(datos, "hotel"), monto(datos.get("monto")));
        } else if ("CHECKOUT".equals(tipo)) {
            new AdminNotificationHelper(this).notificarCheckout(texto(datos, "huesped"),
                    texto(datos, "habitacion"), reservaId);
        }
    }

    private static String texto(Map<String, String> datos, String clave) {
        String valor = datos.get(clave);
        return valor == null ? "" : valor;
    }

    private static double monto(String valor) {
        try {
            return valor == null ? 0 : Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

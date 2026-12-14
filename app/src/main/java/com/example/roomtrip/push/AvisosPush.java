package com.example.roomtrip.push;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * Token de Firebase Cloud Messaging del dispositivo (RF-CL-05, RF-AH-06). Se guarda en
 * {@code usuarios/{uid}.fcmToken}; la Cloud Function de {@code functions/} lo usa para avisar aunque la app
 * esté cerrada. Al cerrar sesión se invalida, para que el siguiente usuario del teléfono no reciba avisos ajenos.
 */
public final class AvisosPush {

    private static final String TAG = "AvisosPush";

    private AvisosPush() {
    }

    /** Pide el token actual y lo deja en el perfil del usuario con sesión. */
    public static void registrar() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(AvisosPush::guardar)
                .addOnFailureListener(e -> Log.w(TAG, "No se pudo obtener el token de mensajería", e));
    }

    static void guardar(@NonNull String token) {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) return;
        FirebaseFirestore.getInstance().collection("usuarios").document(usuario.getUid())
                .update("fcmToken", token)
                .addOnFailureListener(e -> Log.w(TAG, "No se pudo guardar el token", e));
    }

    /** Llamar al cerrar sesión: el token guardado deja de servir. */
    public static void olvidar() {
        FirebaseMessaging.getInstance().deleteToken()
                .addOnFailureListener(e -> Log.w(TAG, "No se pudo invalidar el token", e));
    }
}

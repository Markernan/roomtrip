package com.example.roomtrip.utils;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.roomtrip.R;
import com.example.roomtrip.taxista.PerfilTaxistaActivity;

public class NavegacionHelper {

    public static void configurarBarra(Activity activity, String itemActivo) {
        LinearLayout navTrabajo = activity.findViewById(R.id.navTrabajo);
        LinearLayout navPerfil = activity.findViewById(R.id.navPerfil);

        ImageView ivNavTrabajo = activity.findViewById(R.id.ivNavTrabajo);
        TextView tvNavTrabajo = activity.findViewById(R.id.tvNavTrabajo);

        ImageView ivNavPerfil = activity.findViewById(R.id.ivNavPerfil);
        TextView tvNavPerfil = activity.findViewById(R.id.tvNavPerfil);

        int colorTurquesa = ContextCompat.getColor(activity, R.color.turquesa);
        int colorGris = ContextCompat.getColor(activity, R.color.texto_secundario);

        // 1. Aplicar colores dinámicos
        if ("TRABAJO".equalsIgnoreCase(itemActivo)) {
            if (ivNavTrabajo != null) ImageViewCompat.setImageTintList(ivNavTrabajo, ColorStateList.valueOf(colorTurquesa));
            if (tvNavTrabajo != null) tvNavTrabajo.setTextColor(colorTurquesa);

            if (ivNavPerfil != null) ImageViewCompat.setImageTintList(ivNavPerfil, ColorStateList.valueOf(colorGris));
            if (tvNavPerfil != null) tvNavPerfil.setTextColor(colorGris);
        } else if ("PERFIL".equalsIgnoreCase(itemActivo)) {
            if (ivNavPerfil != null) ImageViewCompat.setImageTintList(ivNavPerfil, ColorStateList.valueOf(colorTurquesa));
            if (tvNavPerfil != null) tvNavPerfil.setTextColor(colorTurquesa);

            if (ivNavTrabajo != null) ImageViewCompat.setImageTintList(ivNavTrabajo, ColorStateList.valueOf(colorGris));
            if (tvNavTrabajo != null) tvNavTrabajo.setTextColor(colorGris);
        }

        // 2. Navegación basada en pila de actividades (Back Stack)
        if (navTrabajo != null) {
            navTrabajo.setOnClickListener(v -> {
                if ("PERFIL".equalsIgnoreCase(itemActivo)) {
                    activity.finish();
                }
            });
        }

        if (navPerfil != null) {
            navPerfil.setOnClickListener(v -> {
                if ("TRABAJO".equalsIgnoreCase(itemActivo)) {
                    Intent intent = new Intent(activity, PerfilTaxistaActivity.class);
                    activity.startActivity(intent);
                }
            });
        }
    }

    /** Impide volver atrás mientras el taxista tiene un servicio activo (ASIGNADO / EN_CAMINO / EN_TRASLADO). */
    public static void bloquearRetrocesoEnServicio(AppCompatActivity activity, @StringRes int mensajeResId) {
        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Toast.makeText(activity, mensajeResId, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
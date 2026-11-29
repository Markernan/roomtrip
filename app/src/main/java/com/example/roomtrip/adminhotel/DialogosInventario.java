package com.example.roomtrip.adminhotel;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.bumptech.glide.Glide;
import com.example.roomtrip.R;
import com.example.roomtrip.data.firebase.Callbacks;
import com.example.roomtrip.data.firebase.FotosRepository;
import com.example.roomtrip.data.firebase.HotelRepository;
import com.example.roomtrip.data.model.CobroAdicional;
import com.example.roomtrip.data.model.EstadoHabitacion;
import com.example.roomtrip.data.model.Habitacion;
import com.example.roomtrip.data.model.RolUsuario;
import com.example.roomtrip.data.model.Servicio;
import com.example.roomtrip.databinding.DialogAgregarHabitacionBinding;
import com.example.roomtrip.databinding.DialogAgregarServicioBinding;
import com.example.roomtrip.utils.ErroresFirebase;
import com.example.roomtrip.utils.RegistroEventos;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Diálogos del administrador de hotel para registrar habitaciones y servicios en Firestore. Los usan
 * Inventario y Configuración del hotel.
 */
public final class DialogosInventario {

    private static final String TAG = "DialogosInventario";

    /** Se llama cuando el elemento quedó guardado, para recargar la lista. */
    public interface AlGuardar {
        void listo();
    }

    private DialogosInventario() {
    }

    /** Registra una habitación: tipo, capacidad (adultos/niños), área en m² y precio por noche. */
    public static void agregarHabitacion(@NonNull Context context, @NonNull String hotelId, double precioMinimoActual,
                                         @NonNull AlGuardar alGuardar) {
        DialogAgregarHabitacionBinding b = DialogAgregarHabitacionBinding.inflate(LayoutInflater.from(context));
        AlertDialog dialogo = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.inventario_nueva_habitacion)
                .setView(b.getRoot())
                .setPositiveButton(R.string.inventario_guardar, null)  // se valida antes de cerrar
                .setNegativeButton(R.string.login_verificacion_cancelar, null)
                .show();
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String tipo = texto(b.etTipoHabitacion);
            int adultos = entero(texto(b.etAdultosHabitacion));
            int ninos = entero(texto(b.etNinosHabitacion));
            Double precio = CobroAdicional.parsearMonto(texto(b.etPrecioHabitacion));
            if (tipo.isEmpty()) {
                b.etTipoHabitacion.setError(context.getString(R.string.cliente_campo_obligatorio));
                return;
            }
            if (adultos < 1) {
                b.etAdultosHabitacion.setError(context.getString(R.string.inventario_error_adultos));
                return;
            }
            if (precio == null || precio <= 0) {
                b.etPrecioHabitacion.setError(context.getString(R.string.cobro_error_monto_invalido));
                return;
            }
            Habitacion habitacion = new Habitacion(tipo, null, precio, EstadoHabitacion.DISPONIBLE);
            habitacion.ponerCapacidad(adultos, ninos);
            habitacion.setAreaM2(entero(texto(b.etAreaHabitacion)));
            v.setEnabled(false);
            new HotelRepository().agregarHabitacion(hotelId, habitacion, precioMinimoActual, ignorado -> {
                RegistroEventos.registrar(RegistroEventos.HOTEL_ACTUALIZADO, RolUsuario.ADMIN_HOTEL,
                        "Habitación agregada: " + tipo);
                Toast.makeText(context, R.string.inventario_habitacion_guardada, Toast.LENGTH_SHORT).show();
                dialogo.dismiss();
                alGuardar.listo();
            }, e -> {
                v.setEnabled(true);
                Log.e(TAG, "No se pudo guardar la habitación", e);
                Toast.makeText(context, ErroresFirebase.mensaje(context, e), Toast.LENGTH_LONG).show();
            });
        });
    }

    /** Abre el selector de imágenes del sistema; lo registra el fragment que muestra el diálogo. */
    public interface SelectorFotos {
        void elegir(@NonNull Callbacks.Exito<List<Uri>> alElegir);
    }

    /** Máximo de imágenes por servicio. */
    public static final int FOTOS_SERVICIO_MAX = 5;

    /**
     * Registra un servicio del hotel (RF-AH-04): nombre, categoría, descripción, si tiene costo, precio e
     * imágenes. Las imágenes se suben a Storage antes de guardar el servicio en Firestore.
     */
    public static void agregarServicio(@NonNull Context context, @NonNull String hotelId,
                                       @NonNull SelectorFotos selector, @NonNull AlGuardar alGuardar) {
        DialogAgregarServicioBinding b = DialogAgregarServicioBinding.inflate(LayoutInflater.from(context));
        List<Uri> elegidas = new ArrayList<>();
        b.swTieneCosto.setOnCheckedChangeListener((boton, conCosto) ->
                b.etPrecioServicio.setVisibility(conCosto ? View.VISIBLE : View.GONE));
        b.btnFotosServicio.setOnClickListener(v -> selector.elegir(uris -> {
            for (Uri uri : uris) {
                if (elegidas.size() < FOTOS_SERVICIO_MAX && !elegidas.contains(uri)) elegidas.add(uri);
            }
            mostrarFotosElegidas(context, b, elegidas);
        }));

        AlertDialog dialogo = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.inventario_nuevo_servicio)
                .setView(b.getRoot())
                .setPositiveButton(R.string.inventario_guardar, null)
                .setNegativeButton(R.string.login_verificacion_cancelar, null)
                .show();
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = texto(b.etNombreServicio);
            if (nombre.isEmpty()) {
                b.etNombreServicio.setError(context.getString(R.string.cliente_campo_obligatorio));
                return;
            }
            boolean tieneCosto = b.swTieneCosto.isChecked();
            double precio = 0;
            if (tieneCosto) {
                Double p = CobroAdicional.parsearMonto(texto(b.etPrecioServicio));
                if (p == null || p <= 0) {
                    b.etPrecioServicio.setError(context.getString(R.string.cobro_error_monto_invalido));
                    return;
                }
                precio = p;
            }
            String categoria = texto(b.etCategoriaServicio);
            Servicio servicio = new Servicio(nombre, categoria.isEmpty() ? context.getString(R.string.inventario_categoria_general)
                    : categoria, precio, true);
            servicio.setTieneCosto(tieneCosto);
            servicio.setDescripcion(texto(b.etDescripcionServicio));

            v.setEnabled(false);
            b.btnFotosServicio.setEnabled(false);
            if (!elegidas.isEmpty()) {
                Toast.makeText(context, R.string.inventario_subiendo_fotos, Toast.LENGTH_SHORT).show();
            }
            Callbacks.Fallo alFallar = e -> {
                v.setEnabled(true);
                b.btnFotosServicio.setEnabled(true);
                Log.e(TAG, "No se pudo guardar el servicio", e);
                Toast.makeText(context, ErroresFirebase.mensaje(context, e), Toast.LENGTH_LONG).show();
            };
            subirFotosServicio(context, hotelId, elegidas, 0, new ArrayList<>(), urls -> {
                servicio.setFotos(urls);
                new HotelRepository().agregarServicio(hotelId, servicio, ignorado -> {
                    RegistroEventos.registrar(RegistroEventos.HOTEL_ACTUALIZADO, RolUsuario.ADMIN_HOTEL,
                            "Servicio agregado: " + nombre);
                    Toast.makeText(context, R.string.inventario_servicio_guardado, Toast.LENGTH_SHORT).show();
                    dialogo.dismiss();
                    alGuardar.listo();
                }, alFallar);
            }, alFallar);
        });
    }

    /** Sube las imágenes una tras otra y devuelve sus URLs en el mismo orden. */
    private static void subirFotosServicio(Context context, String hotelId, List<Uri> uris, int indice,
                                           List<String> urls, Callbacks.Exito<List<String>> listo, Callbacks.Fallo fallo) {
        if (indice >= uris.size()) {
            listo.onExito(urls);
            return;
        }
        new FotosRepository().subirFotoServicio(context, hotelId, uris.get(indice), url -> {
            urls.add(url);
            subirFotosServicio(context, hotelId, uris, indice + 1, urls, listo, fallo);
        }, fallo);
    }

    /** Miniaturas de las imágenes elegidas; tocar una la quita. */
    private static void mostrarFotosElegidas(Context context, DialogAgregarServicioBinding b, List<Uri> elegidas) {
        b.contenedorFotosServicio.removeAllViews();
        int lado = (int) (64 * context.getResources().getDisplayMetrics().density);
        int margen = (int) (6 * context.getResources().getDisplayMetrics().density);
        for (Uri uri : elegidas) {
            ImageView miniatura = new ImageView(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(lado, lado);
            params.setMarginEnd(margen);
            miniatura.setLayoutParams(params);
            miniatura.setScaleType(ImageView.ScaleType.CENTER_CROP);
            miniatura.setContentDescription(context.getString(R.string.inventario_agregar_fotos_servicio));
            Glide.with(miniatura).load(uri).centerCrop().into(miniatura);
            miniatura.setOnClickListener(v -> {
                elegidas.remove(uri);
                mostrarFotosElegidas(context, b, elegidas);
            });
            b.contenedorFotosServicio.addView(miniatura);
        }
        b.btnFotosServicio.setText(elegidas.isEmpty()
                ? context.getString(R.string.inventario_agregar_fotos_servicio)
                : context.getString(R.string.inventario_fotos_servicio_cantidad, elegidas.size(), FOTOS_SERVICIO_MAX));
    }

    private static String texto(EditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }

    private static int entero(String texto) {
        try {
            return texto.isEmpty() ? 0 : Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

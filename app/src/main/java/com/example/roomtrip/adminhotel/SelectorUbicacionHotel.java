package com.example.roomtrip.adminhotel;

import android.app.Activity;
import android.location.Address;
import android.location.Geocoder;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.roomtrip.R;
import com.example.roomtrip.utils.MapaHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

/**
 * Selector de la ubicación del hotel en un mapa (RF-AH-01). El administrador toca el mapa para marcar el
 * hotel; al confirmar se devuelven las coordenadas y la dirección que da el {@link Geocoder} para ese punto.
 */
public final class SelectorUbicacionHotel {

    /** Punto elegido y su dirección (puede ser null si el geocoder no encontró una). */
    public interface AlElegir {
        void elegido(@NonNull LatLng punto, @Nullable String direccion);
    }

    private SelectorUbicacionHotel() {
    }

    /**
     * @param inicial punto ya guardado del hotel, o null
     * @param direccionActual texto del campo de dirección, para centrar el mapa si no hay punto guardado
     */
    public static void mostrar(@NonNull Activity activity, @Nullable LatLng inicial, @Nullable String direccionActual,
                        @NonNull AlElegir alElegir) {
        MapView mapView = new MapView(activity);
        int alto = (int) (360 * activity.getResources().getDisplayMetrics().density);
        FrameLayout contenedor = new FrameLayout(activity);
        contenedor.addView(mapView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, alto));
        mapView.onCreate(null);
        mapView.onStart();
        mapView.onResume();

        LatLng[] elegido = {inicial};
        Marker[] marcador = {null};

        AlertDialog dialogo = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.config_hotel_mapa_titulo)
                .setView(contenedor)
                .setPositiveButton(R.string.config_hotel_mapa_usar, null)
                .setNegativeButton(R.string.login_verificacion_cancelar, null)
                .setOnDismissListener(d -> {
                    mapView.onPause();
                    mapView.onStop();
                    mapView.onDestroy();
                })
                .show();

        mapView.getMapAsync(mapa -> {
            mapa.getUiSettings().setZoomControlsEnabled(true);
            mapa.getUiSettings().setMapToolbarEnabled(false);
            if (inicial != null) {
                marcador[0] = marcar(activity, mapa, null, inicial);
                mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(inicial, MapaHelper.ZOOM_CALLE));
            } else {
                mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(MapaHelper.LIMA, MapaHelper.ZOOM_CIUDAD));
                MapaHelper.buscarLugar(activity, direccionActual, punto -> {
                    if (punto != null && elegido[0] == null && dialogo.isShowing()) {
                        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(punto, MapaHelper.ZOOM_CALLE));
                    }
                });
            }
            mapa.setOnMapClickListener(punto -> {
                elegido[0] = punto;
                marcador[0] = marcar(activity, mapa, marcador[0], punto);
            });
        });

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            LatLng punto = elegido[0];
            if (punto == null) {
                Toast.makeText(activity, R.string.config_hotel_mapa_toca, Toast.LENGTH_SHORT).show();
                return;
            }
            v.setEnabled(false);
            direccionDe(activity, punto, direccion -> {
                alElegir.elegido(punto, direccion);
                dialogo.dismiss();
            });
        });
    }

    private static Marker marcar(Activity activity, GoogleMap mapa, @Nullable Marker actual, LatLng punto) {
        return MapaHelper.ponerMarcador(mapa, actual, punto, activity.getString(R.string.config_hotel_mapa_marcador),
                BitmapDescriptorFactory.HUE_AZURE);
    }

    private interface AlTraducir {
        void direccion(@Nullable String direccion);
    }

    /** Dirección de un punto (geocodificación inversa). Llega en el hilo principal; null si no hay. */
    private static void direccionDe(Activity activity, LatLng punto, AlTraducir resultado) {
        if (!Geocoder.isPresent()) {
            resultado.direccion(null);
            return;
        }
        new Geocoder(activity, Locale.forLanguageTag("es-PE")).getFromLocation(punto.latitude, punto.longitude, 1,
                new Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> direcciones) {
                        String texto = direcciones.isEmpty() ? null : direcciones.get(0).getAddressLine(0);
                        activity.runOnUiThread(() -> resultado.direccion(texto));
                    }

                    @Override
                    public void onError(@Nullable String mensaje) {
                        activity.runOnUiThread(() -> resultado.direccion(null));
                    }
                });
    }
}

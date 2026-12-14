package com.example.roomtrip.taxista;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.EditText;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.roomtrip.data.api.TaxiServicios;
import com.example.roomtrip.R;
import com.example.roomtrip.data.firebase.UsuarioRepository;
import com.example.roomtrip.data.model.PerfilUsuario;
import com.example.roomtrip.data.model.RolUsuario;
import com.example.roomtrip.databinding.ActivityPerfilTaxistaBinding;
import com.example.roomtrip.taxista.data.SesionTaxistaManager;
import com.example.roomtrip.utils.ErroresFirebase;
import com.example.roomtrip.utils.NavegacionHelper;
import com.example.roomtrip.utils.SesionFirebase;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Perfil del taxista: se lee y se guarda en usuarios/{uid} de Firestore. */
public class PerfilTaxistaActivity extends AppCompatActivity {

    private static final String TAG = "PerfilTaxistaActivity";

    private ActivityPerfilTaxistaBinding binding;
    private UsuarioRepository repositorio;
    private SesionTaxistaManager sesion;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        uid = SesionFirebase.uidOVolverAlLogin(this);
        if (uid == null) return;

        binding = ActivityPerfilTaxistaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavegacionHelper.configurarBarra(this, "PERFIL");

        repositorio = new UsuarioRepository();
        sesion = new SesionTaxistaManager(this);

        // Mientras carga se muestra el nombre guardado en la sesión (SharedPreferences)
        binding.etNombres.setText(sesion.getNombre());
        // El correo es el de la cuenta de Firebase Authentication: no se edita aquí
        binding.etCorreo.setEnabled(false);
        binding.btnGuardarCambios.setEnabled(false);
        cargarPerfil();

        // Las fotos se suben cuando se defina Storage o Cloudinary (arquitectura.md, pendientes)
        binding.btnSubirFotoAuto.setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_perfil_taxista_foto_vehiculo, Toast.LENGTH_SHORT).show());
        binding.ivFotoPerfil.setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_perfil_taxista_foto_perfil, Toast.LENGTH_SHORT).show());

        binding.btnGuardarCambios.setOnClickListener(v -> guardarCambios());

        binding.btnVerHistorial.setOnClickListener(v ->
                startActivity(new Intent(this, HistorialServiciosActivity.class)));

        binding.tvCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cargarPerfil() {
        repositorio.obtener(uid, perfil -> {
            binding.btnGuardarCambios.setEnabled(perfil != null);
            if (perfil == null) {
                Toast.makeText(this, R.string.toast_perfil_taxista_no_encontrado, Toast.LENGTH_LONG).show();
                return;
            }
            mostrar(perfil);
            completarDesdePortal(perfil.getCorreo());
        }, e -> {
            Log.e(TAG, "No se pudo leer el perfil", e);
            Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
        });
    }

    private void mostrar(PerfilUsuario perfil) {
        binding.etNombres.setText(perfil.getNombres());
        binding.etApellidos.setText(perfil.getApellidos());
        binding.etTipoDocumento.setText(perfil.getTipoDocumento());
        binding.etNumeroDocumento.setText(perfil.getNumeroDocumento());
        binding.etFechaNacimiento.setText(perfil.getFechaNacimiento());
        binding.etCorreo.setText(perfil.getCorreo());
        binding.etTelefono.setText(perfil.getTelefono());
        binding.etDomicilio.setText(perfil.getDomicilio());
        binding.etPlaca.setText(perfil.getPlaca());
    }

    /**
     * Los datos que el taxista registró en el portal web se muestran aquí: completan los campos vacíos del
     * perfil, y el vehículo y las fotos vienen siempre del portal. Si la API no responde queda lo de Firestore.
     */
    private void completarDesdePortal(String correo) {
        if (TextUtils.isEmpty(correo)) return;
        TaxiServicios.repositorio().buscarPorCorreo(correo, t -> {
            if (t == null || isFinishing() || isDestroyed()) return;
            // Al sincronizar se guardaba el nombre completo en "nombres": se separa como en el portal
            if (texto(binding.etApellidos).isEmpty() && !TextUtils.isEmpty(t.getApellidos())) {
                binding.etNombres.setText(t.getNombres());
                binding.etApellidos.setText(t.getApellidos());
            }
            completar(binding.etTipoDocumento, t.getTipoDocumento());
            completar(binding.etNumeroDocumento, t.getNumeroDocumento());
            completar(binding.etTelefono, t.getTelefono());
            completar(binding.etPlaca, t.getPlaca());

            String vehiculo = t.descripcionVehiculo();
            binding.tvVehiculo.setText(vehiculo);
            binding.tvVehiculo.setVisibility(vehiculo.isEmpty() ? View.GONE : View.VISIBLE);
            if (!TextUtils.isEmpty(t.getFotoUrl())) {
                binding.ivFotoPerfil.setImageTintList(null);
                binding.ivFotoPerfil.setPadding(0, 0, 0, 0); // el margen era para el ícono de ejemplo
                Glide.with(this).load(t.getFotoUrl()).circleCrop().into(binding.ivFotoPerfil);
            }
            if (!TextUtils.isEmpty(t.getFotoVehiculoUrl())) {
                binding.ivFotoAuto.setImageTintList(null);
                binding.layoutSinFotoAuto.setVisibility(View.GONE);
                Glide.with(this).load(t.getFotoVehiculoUrl()).centerCrop().into(binding.ivFotoAuto);
            }
        }, e -> Log.w(TAG, "No se pudieron leer los datos del portal", e));
    }

    private void completar(android.widget.EditText campo, String valor) {
        if (campo.getText().toString().trim().isEmpty() && !TextUtils.isEmpty(valor)) campo.setText(valor);
    }

    /** Guarda con update() solo los campos editables; rol, estado y aprobación no se tocan. */
    private void guardarCambios() {
        String nombres = texto(binding.etNombres);
        if (TextUtils.isEmpty(nombres)) {
            binding.etNombres.setError(getString(R.string.error_perfil_taxista_nombres));
            binding.etNombres.requestFocus();
            return;
        }
        String apellidos = texto(binding.etApellidos);

        Map<String, Object> cambios = new HashMap<>();
        cambios.put(PerfilUsuario.CAMPO_NOMBRES, nombres);
        cambios.put(PerfilUsuario.CAMPO_APELLIDOS, apellidos);
        cambios.put(PerfilUsuario.CAMPO_TIPO_DOCUMENTO, texto(binding.etTipoDocumento));
        cambios.put(PerfilUsuario.CAMPO_NUMERO_DOCUMENTO, texto(binding.etNumeroDocumento));
        cambios.put(PerfilUsuario.CAMPO_FECHA_NACIMIENTO, texto(binding.etFechaNacimiento));
        cambios.put(PerfilUsuario.CAMPO_TELEFONO, texto(binding.etTelefono));
        cambios.put(PerfilUsuario.CAMPO_DOMICILIO, texto(binding.etDomicilio));
        cambios.put(PerfilUsuario.CAMPO_PLACA, texto(binding.etPlaca).toUpperCase(Locale.ROOT));

        binding.btnGuardarCambios.setEnabled(false);
        repositorio.actualizar(uid, cambios, ignorado -> {
            // El nombre se usa al aceptar pedidos (taxistaNombre): se actualiza también en la sesión
            sesion.setNombre((nombres + " " + apellidos).trim());
            Toast.makeText(this, R.string.toast_perfil_taxista_guardado, Toast.LENGTH_SHORT).show();
            finish();
        }, e -> {
            Log.e(TAG, "No se pudo guardar el perfil", e);
            binding.btnGuardarCambios.setEnabled(true);
            Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
        });
    }

    /** Logout (Clase 10): AuthUI.signOut() cierra Firebase y Google; se limpian las sesiones locales. */
    private void cerrarSesion() {
        binding.tvCerrarSesion.setEnabled(false);
        SesionFirebase.cerrarSesion(this, RolUsuario.TAXISTA);
    }

    private static String texto(EditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }
}

package com.example.roomtrip.superadmin;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.example.roomtrip.R;
import com.example.roomtrip.data.firebase.HotelRepository;
import com.example.roomtrip.data.firebase.UsuarioRepository;
import com.example.roomtrip.data.model.EstadoAprobacion;
import com.example.roomtrip.data.model.Hotel;
import com.example.roomtrip.data.model.PerfilUsuario;
import com.example.roomtrip.data.model.RolUsuario;
import com.example.roomtrip.utils.ErroresFirebase;
import com.example.roomtrip.utils.PerfilDialogHelper;
import com.example.roomtrip.utils.RegistroEventos;
import com.example.roomtrip.utils.SesionFirebase;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {

    private CardView cardHotelesRegistrados, cardUsuariosTotales, cardHotelesActivos, cardTaxistasAprobar;
    private CardView cardGestionHoteles, cardGestionUsuarios, cardReporteGlobal, cardAuditoria;
    private BottomNavigationView bottomNav;

    private static final String TAG = "DashboardActivity";
    private static boolean avisoPendientesMostrado;
    private String uid;
    private String nombreActual = "SuperAdmin";

    private static final String CHANNEL_ID = "superadmin_alerts";
    private static final int NOTIFICATION_ID = 101;
    private static final String URL_WEB_TAXISTAS = "https://portal-web-7oe536zvqa-uc.a.run.app/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Lab 6: la sesión la lleva Firebase Authentication (el login ya validó el rol SUPERADMIN)
        uid = SesionFirebase.uidOVolverAlLogin(this);
        if (uid == null) return;

        setContentView(R.layout.activity_superadmin_dashboard);

        // Registrar canal de notificaciones
        createNotificationChannel();
        verificarPermisoNotificaciones();

        // Panel de control y Gestión
        cardHotelesRegistrados = findViewById(R.id.cardHotelesRegistrados);
        cardUsuariosTotales = findViewById(R.id.cardUsuariosTotales);
        cardHotelesActivos = findViewById(R.id.cardHotelesActivos);
        cardTaxistasAprobar = findViewById(R.id.cardTaxistasAprobar);

        // Accesos rápidos
        cardGestionHoteles = findViewById(R.id.cardGestionHoteles);
        cardGestionUsuarios = findViewById(R.id.cardGestionUsuarios);
        cardReporteGlobal = findViewById(R.id.cardReporteGlobal);
        cardAuditoria = findViewById(R.id.cardAuditoria);

        bottomNav = findViewById(R.id.bottomNav);

        setupClickListeners();
        setupBottomNavigation();

        findViewById(R.id.btnCargarDemo).setOnClickListener(v -> cargarDatosDemo(v));
        cargarSaludo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (uid != null) cargarResumen();
    }

    private void cargarSaludo() {
        new UsuarioRepository().obtener(uid, perfil -> {
            if (perfil == null) return;
            nombreActual = perfil.nombreCompleto();
            TextView tvSaludo = findViewById(R.id.tvSaludoSuperAdmin);
            tvSaludo.setText(getString(R.string.superadmin_saludo, perfil.primerNombre()));
        }, e -> Log.w(TAG, "No se pudo leer el perfil del superadmin", e));
    }

    /** Panel de control con datos reales de Firestore: hoteles, activos, usuarios y taxistas por aprobar. */
    private void cargarResumen() {
        new com.example.roomtrip.data.firebase.ReservaRepository().obtenerTodas(reservas -> {
            int activas = 0;
            int pendientesCheckout = 0;
            double ingresos = 0;
            for (com.example.roomtrip.data.model.Reserva r : reservas) {
                if (r.getEstado() == com.example.roomtrip.data.model.EstadoReserva.CONFIRMADA
                        || r.getEstado() == com.example.roomtrip.data.model.EstadoReserva.EN_CURSO) activas++;
                if (r.getEstadoCheckout() == com.example.roomtrip.data.model.EstadoCheckout.PENDIENTE) pendientesCheckout++;
                ingresos += r.getMontoCobrado();
            }
            ((TextView) findViewById(R.id.tvReservasActivas)).setText(String.valueOf(activas));
            ((TextView) findViewById(R.id.tvCheckoutsGlobal)).setText(String.valueOf(pendientesCheckout));
            ((TextView) findViewById(R.id.tvIngresosGlobal)).setText(
                    String.format(java.util.Locale.US, "S/%,.0f", ingresos));
        }, this::mostrarError);

        new HotelRepository().obtenerTodos(hoteles -> {
            int activos = 0;
            for (Hotel h : hoteles) if (h.getEstado() != null && h.getEstado().esActivo()) activos++;
            ((TextView) findViewById(R.id.tvTotalHoteles)).setText(String.valueOf(hoteles.size()));
            ((TextView) findViewById(R.id.tvHotelesActivos)).setText(String.valueOf(activos));
        }, this::mostrarError);

        new UsuarioRepository().obtenerTodos(usuarios -> {
            int pendientes = 0;
            for (PerfilUsuario u : usuarios) {
                if (u.getRol() == RolUsuario.TAXISTA && u.getEstadoAprobacion() == EstadoAprobacion.PENDIENTE) pendientes++;
            }
            ((TextView) findViewById(R.id.tvTotalUsuarios)).setText(String.valueOf(usuarios.size()));
            ((TextView) findViewById(R.id.tvBadgeTaxistas)).setText(String.valueOf(pendientes));
            ((TextView) findViewById(R.id.tvTaxistasPendientes)).setText(
                    getResources().getQuantityString(R.plurals.superadmin_taxistas_pendientes, pendientes, pendientes));
            // Aviso una sola vez por apertura de la app si hay solicitudes nuevas
            if (pendientes > 0 && !avisoPendientesMostrado) {
                avisoPendientesMostrado = true;
                lanzarNotificacionSolicitudTaxista();
            }
        }, this::mostrarError);
    }

    /** Crea hoteles de ejemplo con habitaciones y servicios (solo si todavía no hay hoteles). */
    private void cargarDatosDemo(View boton) {
        boton.setEnabled(false);
        new HotelRepository().cargarDatosDemo(creados -> {
            boton.setEnabled(true);
            if (creados == 0) {
                Toast.makeText(this, R.string.superadmin_demo_ya_existe, Toast.LENGTH_LONG).show();
                return;
            }
            RegistroEventos.registrar(RegistroEventos.DATOS_DEMO, RolUsuario.SUPERADMIN,
                    "Se cargaron " + creados + " hoteles de demostración");
            Toast.makeText(this, getString(R.string.superadmin_demo_creada, creados), Toast.LENGTH_LONG).show();
            cargarResumen();
        }, e -> {
            boton.setEnabled(true);
            mostrarError(e);
        });
    }

    private void mostrarError(Exception e) {
        Log.e(TAG, "Error de Firestore en el panel", e);
        Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Alertas Superadmin";
            String description = "Canal para notificaciones de solicitudes y alertas del sistema";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void verificarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }

    public void lanzarNotificacionSolicitudTaxista() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                verificarPermisoNotificaciones();
                return;
            }
        }

        Intent intent = new Intent(this, TaxistasActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(URL_WEB_TAXISTAS));
        PendingIntent webPendingIntent = PendingIntent.getActivity(this, 1, webIntent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Nueva solicitud")
                .setContentText("Nueva solicitud de taxista por aprobar")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .addAction(R.drawable.ic_web, "Ver en Web", webPendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        try {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void setupClickListeners() {
        View cardPerfilSuperAdmin = findViewById(R.id.cardPerfilSuperAdmin);
        if (cardPerfilSuperAdmin != null) {
            cardPerfilSuperAdmin.setOnClickListener(v -> {
                PerfilDialogHelper.mostrarDialogoPerfil(this, "SuperAdmin", nombreActual, nuevoNombre -> {
                    nombreActual = nuevoNombre;
                    TextView tvSaludo = findViewById(R.id.tvSaludoSuperAdmin);
                    if (tvSaludo != null) {
                        tvSaludo.setText(getString(R.string.superadmin_saludo, nuevoNombre));
                    }
                });
            });
        }

        // Redirecciones Panel
        cardHotelesRegistrados.setOnClickListener(v -> startActivity(new Intent(this, HotelesActivity.class)));
        cardUsuariosTotales.setOnClickListener(v -> startActivity(new Intent(this, UsuariosActivity.class)));
        cardHotelesActivos.setOnClickListener(v -> startActivity(new Intent(this, HotelesActivity.class)));
        cardTaxistasAprobar.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(URL_WEB_TAXISTAS))));

        // Redirecciones Accesos rápidos
        cardGestionHoteles.setOnClickListener(v -> startActivity(new Intent(this, HotelesActivity.class)));
        cardGestionUsuarios.setOnClickListener(v -> startActivity(new Intent(this, UsuariosActivity.class)));
        cardReporteGlobal.setOnClickListener(v -> startActivity(new Intent(this, ReportesActivity.class)));
        cardAuditoria.setOnClickListener(v -> startActivity(new Intent(this, AuditoriaActivity.class)));
    }

    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_inicio);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                return true;
            } else if (id == R.id.nav_hoteles) {
                startActivity(new Intent(this, HotelesActivity.class));
                return true;
            } else if (id == R.id.nav_usuarios) {
                startActivity(new Intent(this, UsuariosActivity.class));
                return true;
            } else if (id == R.id.nav_auditoria) {
                startActivity(new Intent(this, AuditoriaActivity.class));
                return true;
            }
            return false;
        });
    }
}
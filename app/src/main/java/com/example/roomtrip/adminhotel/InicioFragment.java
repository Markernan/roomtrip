package com.example.roomtrip.adminhotel;

import android.widget.TextView;
import com.example.roomtrip.data.firebase.ReservaRepository;
import com.example.roomtrip.data.model.EstadoCheckout;
import com.example.roomtrip.data.model.EstadoReserva;
import com.example.roomtrip.data.model.Hotel;
import com.example.roomtrip.data.model.Reserva;
import com.google.firebase.firestore.ListenerRegistration;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;

import com.example.roomtrip.R;
import com.example.roomtrip.databinding.FragmentInicioBinding;
import com.example.roomtrip.data.firebase.HotelRepository;
import com.example.roomtrip.data.firebase.UsuarioRepository;
import com.example.roomtrip.utils.PerfilDialogHelper;
import com.example.roomtrip.utils.SesionFirebase;

public class InicioFragment extends Fragment {

    private FragmentInicioBinding binding;
    private String nombreAdmin = "Admin Hotel";

    public InicioFragment() {
        super(R.layout.fragment_inicio);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentInicioBinding.bind(view);

        // --- 1. Perfil del Admin ---
        binding.cardPerfilAdmin.setOnClickListener(v ->
                PerfilDialogHelper.mostrarDialogoPerfil(requireActivity(), "Admin", nombreAdmin,
                        nuevoNombre -> nombreAdmin = nuevoNombre));
        cargarDatosHotel();
        escucharResumen();

        // --- 2. Navegaciones individuales ---
        // Botón Verde Superior "Completar configuración"
        enlazarNavegacion(binding.btnCompletarConfiguracion, R.id.action_inicioFragment_to_configuracionHotelFragment, null);

        // Tarjeta "Editar hotel" (Accesos rápidos)
        enlazarNavegacion(binding.cardEditarHotel, R.id.action_inicioFragment_to_configuracionHotelFragment, null);

        // Notificaciones
        enlazarNavegacion(binding.icNotifications, R.id.action_inicioFragment_to_notificacionesFragment, null);

        // Lab 6: las tarjetas de checkout llevan a la lista real de checkouts (Firestore)
        enlazarNavegacion(binding.cardCheckoutMaria, R.id.action_inicioFragment_to_checkoutsFragment, null);
        enlazarNavegacion(binding.cardCheckoutCarlos, R.id.action_inicioFragment_to_checkoutsFragment, null);

        // Traslados en Curso
        enlazarNavegacion(binding.cardTrasladosEnCurso, R.id.action_inicioFragment_to_trasladosEnCursoFragment, null);

        // Checkouts
        enlazarNavegacion(binding.cardCheckout, R.id.action_inicioFragment_to_checkoutsFragment, null);

        // Valoraciones
        enlazarNavegacion(binding.cardValoraciones, R.id.action_inicioFragment_to_valoracionesFragment, null);
    }

    /** Nombre y dirección del hotel del administrador (hoteles/{id}) y su nombre (usuarios/{uid}). */
    private void cargarDatosHotel() {
        String hotelId = AdminSession.getHotelId(requireContext());
        binding.tvNombreHotelInicio.setText(AdminSession.getHotelNombre(requireContext()));
        if (!hotelId.isEmpty()) {
            new HotelRepository().obtener(hotelId, hotel -> {
                if (binding == null || hotel == null) return;
                binding.tvNombreHotelInicio.setText(hotel.getNombre());
                binding.tvDireccionHotelInicio.setText(hotel.getUbicacion());
            }, e -> Log.e("InicioFragment", "No se pudo leer el hotel", e));
        }
        String uid = SesionFirebase.uidActual();
        if (uid != null) {
            new UsuarioRepository().obtener(uid, perfil -> {
                if (perfil != null && !perfil.nombreCompleto().isEmpty()) nombreAdmin = perfil.nombreCompleto();
            }, e -> Log.e("InicioFragment", "No se pudo leer el perfil", e));
        }
    }

    private void enlazarNavegacion(View destino, int actionId, @Nullable Bundle args) {
        destino.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            NavDestination actual = navController.getCurrentDestination();
            if (actual != null && actual.getId() == R.id.inicioFragment) {
                navController.navigate(actionId, args);
            }
        });
    }

    // ---------- Resumen con datos reales del hotel (reservas y habitaciones de Firestore) ----------

    private ListenerRegistration registroResumen;
    private int totalHabitaciones;
    private List<Reserva> reservasHotel = new ArrayList<>();

    private void escucharResumen() {
        // Sin datos todavía: nada de cifras de ejemplo
        binding.tvBadgeAvisos.setVisibility(View.GONE);
        binding.layoutAvisoVisibilidad.setVisibility(View.GONE);
        mostrarResumen();
        String hotelId = AdminSession.getHotelId(requireContext());
        if (hotelId.isEmpty()) return;
        new HotelRepository().obtenerHabitaciones(hotelId, habitaciones -> {
            if (binding == null) return;
            totalHabitaciones = habitaciones.size();
            mostrarResumen();
            revisarVisibilidad(hotelId);
        }, e -> Log.w("InicioAdmin", "No se pudieron leer las habitaciones", e));
        registroResumen = new ReservaRepository().escucharDeHotel(hotelId, reservas -> {
            if (binding == null) return;
            reservasHotel = reservas;
            mostrarResumen();
        }, e -> Log.w("InicioAdmin", "No se pudieron leer las reservas", e));
    }

    /** El aviso de "tu hotel aún no es visible" solo aparece si de verdad falta completar la configuración. */
    private void revisarVisibilidad(String hotelId) {
        new HotelRepository().obtener(hotelId, hotel -> {
            if (binding == null || hotel == null) return;
            boolean incompleto = totalHabitaciones == 0 || !Hotel.tieneFotosSuficientes(hotel.getFotos());
            binding.layoutAvisoVisibilidad.setVisibility(incompleto ? View.VISIBLE : View.GONE);
            binding.btnCompletarConfiguracion.setVisibility(incompleto ? View.VISIBLE : View.GONE);
        }, e -> Log.w("InicioAdmin", "No se pudo leer el hotel", e));
    }

    private void mostrarResumen() {
        String hoy = LocalDate.now().toString();
        List<Reserva> pendientes = new ArrayList<>();
        int ocupadas = 0;
        int chats = 0;
        double ingresos = 0;
        for (Reserva r : reservasHotel) {
            if (r.getEstadoCheckout() == EstadoCheckout.PENDIENTE) pendientes.add(r);
            boolean activa = r.getEstado() == EstadoReserva.CONFIRMADA || r.getEstado() == EstadoReserva.EN_CURSO;
            if (activa && r.getFechaEntrada() != null && r.getFechaSalida() != null
                    && r.getFechaEntrada().compareTo(hoy) <= 0 && r.getFechaSalida().compareTo(hoy) > 0) {
                ocupadas++;
            }
            if (r.chatDisponible()) chats++;
            ingresos += r.getMontoCobrado();
        }
        binding.tvCheckoutsConteo.setText(String.valueOf(pendientes.size()));
        binding.tvOcupacion.setText(ocupadas + "/" + totalHabitaciones);
        binding.tvMensajes.setText(String.valueOf(chats));
        binding.tvIngresos.setText(String.format(Locale.US, "S/%,.0f", ingresos));
        mostrarPendiente(pendientes, 0, binding.cardCheckoutMaria, binding.tvNombreCheckout1,
                binding.tvHabCheckout1, binding.tvHoraCheckout1);
        mostrarPendiente(pendientes, 1, binding.cardCheckoutCarlos, binding.tvNombreCheckout2,
                binding.tvHabCheckout2, binding.tvHoraCheckout2);
    }

    private void mostrarPendiente(List<Reserva> pendientes, int i, View tarjeta, TextView nombre,
                                  TextView habitacion, TextView hora) {
        if (i >= pendientes.size()) {
            tarjeta.setVisibility(View.GONE);
            return;
        }
        Reserva r = pendientes.get(i);
        tarjeta.setVisibility(View.VISIBLE);
        nombre.setText(r.getClienteNombre());
        habitacion.setText(r.getHabitacionTipo());
        hora.setText(r.getFechaCheckout() == null ? ""
                : new SimpleDateFormat("hh:mm a", Locale.US).format(r.getFechaCheckout()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (registroResumen != null) registroResumen.remove();
        registroResumen = null;
        binding = null;
    }
}

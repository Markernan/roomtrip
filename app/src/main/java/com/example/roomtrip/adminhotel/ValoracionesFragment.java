package com.example.roomtrip.adminhotel;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.roomtrip.R;
import com.example.roomtrip.data.firebase.ReservaRepository;
import com.example.roomtrip.data.model.Valoracion;
import com.example.roomtrip.data.model.ValoracionHotel;
import com.example.roomtrip.databinding.FragmentValoracionesBinding;
import com.example.roomtrip.utils.ErroresFirebase;

import java.util.ArrayList;
import java.util.List;

/** Valoraciones que dejaron los clientes en el checkout (colección valoraciones, Lab 6). */
public class ValoracionesFragment extends Fragment {

    private FragmentValoracionesBinding binding;

    public ValoracionesFragment() {
        super(R.layout.fragment_valoraciones);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentValoracionesBinding.bind(view);

        // Flecha atrás
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        binding.rvValoraciones.setLayoutManager(new LinearLayoutManager(requireContext()));

        String hotelId = AdminSession.getHotelId(requireContext());
        if (hotelId.isEmpty()) return;
        new ReservaRepository().obtenerValoraciones(hotelId, lista -> {
            if (binding == null) return;
            List<Valoracion> vista = new ArrayList<>();
            for (ValoracionHotel v : lista) vista.add(v.aVista());
            binding.rvValoraciones.setAdapter(new ValoracionAdapter(vista));
            mostrarResumen(lista);
            if (vista.isEmpty()) {
                Toast.makeText(requireContext(), R.string.valoraciones_vacio, Toast.LENGTH_SHORT).show();
            }
        }, e -> {
            Log.e("ValoracionesFragment", "No se pudieron leer las valoraciones", e);
            if (isAdded()) Toast.makeText(requireContext(), ErroresFirebase.mensaje(requireContext(), e), Toast.LENGTH_LONG).show();
        });
    }

    /** Promedio, estrellas y distribución calculados con las valoraciones reales del hotel. */
    private void mostrarResumen(List<ValoracionHotel> lista) {
        int[] porEstrella = new int[6];
        double suma = 0;
        for (ValoracionHotel v : lista) {
            suma += v.getCalificacion();
            porEstrella[(int) Math.max(1, Math.min(5, Math.round(v.getCalificacion())))]++;
        }
        double promedio = lista.isEmpty() ? 0 : suma / lista.size();
        int llenas = (int) Math.round(promedio);
        binding.tvPromedio.setText(lista.isEmpty() ? "—" : String.format(java.util.Locale.US, "%.1f", promedio));
        binding.tvEstrellas.setText("★★★★★".substring(0, llenas) + "☆☆☆☆☆".substring(llenas));
        binding.tvBasadoEn.setText(getString(R.string.valoraciones_basado_en, lista.size()));
        com.example.roomtrip.databinding.ItemRatingBarRowBinding[] filas = {binding.filaEstrellas1,
                binding.filaEstrellas2, binding.filaEstrellas3, binding.filaEstrellas4, binding.filaEstrellas5};
        for (int e = 1; e <= 5; e++) {
            filas[e - 1].tvStarLabel.setText(e + "★");
            filas[e - 1].progressStar.setMax(Math.max(1, lista.size()));
            filas[e - 1].progressStar.setProgress(porEstrella[e]);
            filas[e - 1].tvStarCount.setText(String.valueOf(porEstrella[e]));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

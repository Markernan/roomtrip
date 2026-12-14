package com.example.roomtrip.taxista;

import android.os.Bundle;
import android.widget.Button;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.roomtrip.R;

public class FinalizadoActivity extends AppCompatActivity {

    private Button btnVolverBuscar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finalizado);

        btnVolverBuscar = findViewById(R.id.btnVolverBuscar);

        // Regresa a SolicitadoActivity limpiando el historial de pantallas
        btnVolverBuscar.setOnClickListener(v -> volverABuscarClientes());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                volverABuscarClientes();
            }
        });
    }

    private void volverABuscarClientes() {
        SolicitadoActivity.volverABuscarPasajeros(this);
    }
}
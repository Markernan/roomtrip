package com.example.roomtrip.taxista;

import android.content.Intent;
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
        Intent intent = new Intent(FinalizadoActivity.this, SolicitadoActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
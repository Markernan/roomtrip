package com.example.roomtrip.superadmin;

import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.roomtrip.R;
import com.example.roomtrip.data.firebase.HotelRepository;
import com.example.roomtrip.data.firebase.ReservaRepository;
import com.example.roomtrip.data.model.EstadoReserva;
import com.example.roomtrip.data.model.Hotel;
import com.example.roomtrip.data.model.Reserva;
import com.example.roomtrip.utils.ErroresFirebase;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportesActivity extends AppCompatActivity {

    private RecyclerView rvReportes;
    private ImageButton btnBack, btnCalendario;
    private Button btnExportarPDF;
    private TextInputEditText etBuscarHotelReporte;
    private Chip chipEsteMes, chipTrimestre, chipAnual;
    private TextView tvIngresosGlobal, tvReservasGlobal, tvHotelTopGlobal, tvFechaFiltroActivo;
    private ReporteHotelAdapter adapter;

    private final List<Hotel> allHoteles = new ArrayList<>();
    private final List<Reserva> allReservas = new ArrayList<>();
    private final List<Hotel> hotelesFiltrados = new ArrayList<>();
    // Total global de ingresos del periodo: lo usa tambien el PDF para calcular los porcentajes
    private double totalIngresosGlobalActual = 0.0;

    private String periodoActual = "ESTE_MES";
    private LocalDate fechaPersonalizada = null;
    private String queryBusqueda = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_superadmin_reportes);

        rvReportes = findViewById(R.id.rvReportes);
        btnBack = findViewById(R.id.btnBack);
        btnExportarPDF = findViewById(R.id.btnExportarPDF);
        btnCalendario = findViewById(R.id.btnCalendario);
        etBuscarHotelReporte = findViewById(R.id.etBuscarHotelReporte);
        chipEsteMes = findViewById(R.id.chipEsteMes);
        chipTrimestre = findViewById(R.id.chipTrimestre);
        chipAnual = findViewById(R.id.chipAnual);
        tvIngresosGlobal = findViewById(R.id.tvIngresosGlobal);
        tvReservasGlobal = findViewById(R.id.tvReservasGlobal);
        tvHotelTopGlobal = findViewById(R.id.tvHotelTopGlobal);
        tvFechaFiltroActivo = findViewById(R.id.tvFechaFiltroActivo);

        rvReportes.setLayoutManager(new LinearLayoutManager(this));
        rvReportes.setNestedScrollingEnabled(false);

        adapter = new ReporteHotelAdapter(this, new ArrayList<>(), hotel -> {
            Intent intent = new Intent(ReportesActivity.this, DetalleHotelReporteActivity.class);
            intent.putExtra("hotel", hotel);
            intent.putExtra("PERIODO", periodoActual);
            startActivity(intent);
        });
        rvReportes.setAdapter(adapter);

        cargarDatosFirestore();

        btnBack.setOnClickListener(v -> finish());
        btnExportarPDF.setOnClickListener(v -> exportarPdfReporte());

        chipEsteMes.setOnClickListener(v -> seleccionarPeriodo("ESTE_MES"));
        chipTrimestre.setOnClickListener(v -> seleccionarPeriodo("TRIMESTRE"));
        chipAnual.setOnClickListener(v -> seleccionarPeriodo("ANUAL"));
        btnCalendario.setOnClickListener(v -> mostrarSelectorFecha());

        etBuscarHotelReporte.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                queryBusqueda = s != null ? s.toString().toLowerCase().trim() : "";
                procesarYMostrarDatos();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        seleccionarPeriodo("ESTE_MES");
        setupBottomNavigation();
    }

    private void cargarDatosFirestore() {
        new HotelRepository().obtenerTodos(hoteles -> {
            allHoteles.clear();
            allHoteles.addAll(hoteles);
            procesarYMostrarDatos();

            new ReservaRepository().obtenerTodas(reservas -> {
                allReservas.clear();
                allReservas.addAll(reservas);
                procesarYMostrarDatos();
            }, e -> {
                Log.w("ReportesActivity", "No se pudieron cargar las reservas, mostrando hoteles sin actividad", e);
                procesarYMostrarDatos();
            });
        }, this::mostrarError);
    }

    private void seleccionarPeriodo(String periodo) {
        periodoActual = periodo;
        fechaPersonalizada = null;

        if (tvFechaFiltroActivo != null) {
            tvFechaFiltroActivo.setVisibility(View.GONE);
        }

        resetearChips();
        int colorBlanco = ContextCompat.getColor(this, R.color.blanco);

        switch (periodo) {
            case "ESTE_MES":
                chipEsteMes.setChipBackgroundColorResource(R.color.turquesa);
                chipEsteMes.setTextColor(colorBlanco);
                chipEsteMes.setChipStrokeColorResource(R.color.turquesa);
                break;
            case "TRIMESTRE":
                chipTrimestre.setChipBackgroundColorResource(R.color.turquesa);
                chipTrimestre.setTextColor(colorBlanco);
                chipTrimestre.setChipStrokeColorResource(R.color.turquesa);
                break;
            case "ANUAL":
                chipAnual.setChipBackgroundColorResource(R.color.turquesa);
                chipAnual.setTextColor(colorBlanco);
                chipAnual.setChipStrokeColorResource(R.color.turquesa);
                break;
        }
        procesarYMostrarDatos();
    }

    private void resetearChips() {
        int colorTexto = ContextCompat.getColor(this, R.color.texto_principal);

        chipEsteMes.setChipBackgroundColorResource(R.color.blanco);
        chipEsteMes.setTextColor(colorTexto);
        chipEsteMes.setChipStrokeColorResource(R.color.texto_secundario);

        chipTrimestre.setChipBackgroundColorResource(R.color.blanco);
        chipTrimestre.setTextColor(colorTexto);
        chipTrimestre.setChipStrokeColorResource(R.color.texto_secundario);

        chipAnual.setChipBackgroundColorResource(R.color.blanco);
        chipAnual.setTextColor(colorTexto);
        chipAnual.setChipStrokeColorResource(R.color.texto_secundario);
    }

    private void mostrarSelectorFecha() {
        LocalDate hoy = LocalDate.now();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            fechaPersonalizada = LocalDate.of(year, month + 1, dayOfMonth);
            periodoActual = "PERSONALIZADO";
            resetearChips();
            String fechaFmt = String.format(Locale.US, "%02d/%02d/%d", fechaPersonalizada.getDayOfMonth(), fechaPersonalizada.getMonthValue(), fechaPersonalizada.getYear());
            if (tvFechaFiltroActivo != null) {
                tvFechaFiltroActivo.setText("Filtrando por fecha: " + fechaFmt);
                tvFechaFiltroActivo.setVisibility(View.VISIBLE);
            }
            Toast.makeText(this, "Filtrando por fecha: " + fechaFmt, Toast.LENGTH_SHORT).show();
            procesarYMostrarDatos();
        }, hoy.getYear(), hoy.getMonthValue() - 1, hoy.getDayOfMonth());
        dialog.show();
    }

    private LocalDate obtenerFechaReserva(Reserva r) {
        if (r.getFechaCobro() != null) {
            return r.getFechaCobro().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (r.getFechaCreacion() != null) {
            return r.getFechaCreacion().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (r.getFechaEntrada() != null) {
            try {
                return LocalDate.parse(r.getFechaEntrada());
            } catch (Exception ignored) {}
        }
        return LocalDate.now();
    }

    private boolean cumpleFiltroFecha(LocalDate dia) {
        LocalDate hoy = LocalDate.now();
        switch (periodoActual) {
            case "ESTE_MES":
                return dia.getYear() == hoy.getYear() && dia.getMonth() == hoy.getMonth();
            case "TRIMESTRE":
                return !dia.isBefore(hoy.minusMonths(3)) && !dia.isAfter(hoy);
            case "ANUAL":
                return dia.getYear() == hoy.getYear();
            case "PERSONALIZADO":
                return fechaPersonalizada != null && dia.equals(fechaPersonalizada);
            default:
                return true;
        }
    }

    private String obtenerTextoPeriodo() {
        switch (periodoActual) {
            case "ESTE_MES": return "Este mes";
            case "TRIMESTRE": return "Último trimestre";
            case "ANUAL": return "Anual";
            case "PERSONALIZADO":
                return fechaPersonalizada != null ? fechaPersonalizada.toString() : "Personalizado";
            default: return periodoActual;
        }
    }

    private void procesarYMostrarDatos() {
        if (allHoteles.isEmpty()) return;

        Map<String, Hotel> porId = new HashMap<>();
        for (Hotel h : allHoteles) {
            h.setReservasReporte(0);
            h.setMontoReporte(0.0);
            porId.put(h.getId(), h);
        }

        int totalReservasGlobal = 0;
        double totalIngresosGlobal = 0.0;

        for (Reserva r : allReservas) {
            if (r.getEstado() == EstadoReserva.CANCELADA) continue;
            LocalDate dia = obtenerFechaReserva(r);
            if (!cumpleFiltroFecha(dia)) continue;

            Hotel h = porId.get(r.getHotelId());
            if (h == null) continue;

            double monto = r.getMontoCobrado() > 0 ? r.getMontoCobrado() : r.getMontoTotal();
            h.setReservasReporte(h.getReservasReporte() + 1);
            h.setMontoReporte(h.getMontoReporte() + monto);

            totalReservasGlobal++;
            totalIngresosGlobal += monto;
        }

        allHoteles.sort((a, b) -> Double.compare(b.getMontoReporte(), a.getMontoReporte()));

        Hotel hotelTop = (!allHoteles.isEmpty() && allHoteles.get(0).getMontoReporte() > 0) ? allHoteles.get(0) : null;
        double maxMonto = hotelTop != null ? hotelTop.getMontoReporte() : 0.0;

        totalIngresosGlobalActual = totalIngresosGlobal;
        tvIngresosGlobal.setText(String.format(Locale.US, "S/ %.2f", totalIngresosGlobal));
        tvReservasGlobal.setText(String.valueOf(totalReservasGlobal));
        tvHotelTopGlobal.setText(hotelTop != null ? hotelTop.getNombre() : "Ninguno");

        hotelesFiltrados.clear();
        for (Hotel h : allHoteles) {
            boolean coincide = queryBusqueda.isEmpty() ||
                    (h.getNombre() != null && h.getNombre().toLowerCase().contains(queryBusqueda)) ||
                    (h.getUbicacion() != null && h.getUbicacion().toLowerCase().contains(queryBusqueda));
            if (coincide) {
                hotelesFiltrados.add(h);
            }
        }

        adapter.actualizarDatos(hotelesFiltrados, maxMonto, totalIngresosGlobal);
    }

    private void exportarPdfReporte() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#1C1B1F"));
        titlePaint.setTextSize(18);
        titlePaint.setFakeBoldText(true);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.parseColor("#625B71"));
        subPaint.setTextSize(11);

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#18C0C1"));
        headerPaint.setTextSize(12);
        headerPaint.setFakeBoldText(true);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E0E0E0"));
        linePaint.setStrokeWidth(1);

        int y = 50;
        canvas.drawText("Reporte Global de Reserva - RoomTrip", 40, y, titlePaint);
        y += 22;

        String fechaGen = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        canvas.drawText("Período: " + obtenerTextoPeriodo() + "  |  Generado: " + fechaGen, 40, y, subPaint);
        y += 20;

        // Si hay una búsqueda activa la tabla no trae todos los hoteles: se avisa en el propio reporte
        if (!queryBusqueda.isEmpty()) {
            canvas.drawText("Tabla filtrada por la búsqueda \"" + queryBusqueda
                    + "\". El resumen de arriba es global.", 40, y, subPaint);
            y += 20;
        }

        canvas.drawLine(40, y, 555, y, linePaint);
        y += 25;

        // Resumen
        canvas.drawText("RESUMEN EJECUTIVO", 40, y, headerPaint);
        y += 20;

        subPaint.setFakeBoldText(true);
        canvas.drawText("Ingresos Totales: " + (tvIngresosGlobal != null ? tvIngresosGlobal.getText().toString() : "S/ 0.00"), 40, y, subPaint);
        y += 18;
        canvas.drawText("Total Reservas: " + (tvReservasGlobal != null ? tvReservasGlobal.getText().toString() : "0"), 40, y, subPaint);
        y += 18;
        canvas.drawText("Hotel Top: " + (tvHotelTopGlobal != null ? tvHotelTopGlobal.getText().toString() : "Ninguno"), 40, y, subPaint);
        subPaint.setFakeBoldText(false);
        y += 30;

        canvas.drawLine(40, y, 555, y, linePaint);
        y += 25;

        // Tabla
        canvas.drawText("DESEMPEÑO POR HOTEL", 40, y, headerPaint);
        y += 20;

        Paint tableHeaderBg = new Paint();
        tableHeaderBg.setColor(Color.parseColor("#F2F5FA"));
        canvas.drawRect(40, y - 14, 555, y + 6, tableHeaderBg);

        Paint tableHeaderText = new Paint();
        tableHeaderText.setColor(Color.parseColor("#1C1B1F"));
        tableHeaderText.setTextSize(10);
        tableHeaderText.setFakeBoldText(true);

        canvas.drawText("Hotel", 45, y, tableHeaderText);
        canvas.drawText("Reservas", 320, y, tableHeaderText);
        canvas.drawText("Monto (S/)", 400, y, tableHeaderText);
        canvas.drawText("% Total", 490, y, tableHeaderText);
        y += 22;

        Paint rowText = new Paint();
        rowText.setColor(Color.parseColor("#1C1B1F"));
        rowText.setTextSize(10);

        // El porcentaje se calcula sobre el total global, el mismo que imprime el resumen de arriba.
        // Si se calculara sobre los hoteles filtrados, la tabla sumaría 100 % de una cifra distinta
        double totalGlobalIngresos = totalIngresosGlobalActual;

        for (Hotel h : hotelesFiltrados) {
            if (y > 780) {
                document.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(595, 842, document.getPages().size() + 1).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 50;
            }

            double porcentaje = totalGlobalIngresos > 0 ? (h.getMontoReporte() / totalGlobalIngresos) * 100 : 0.0;

            canvas.drawText(h.getNombre() != null ? h.getNombre() : "", 45, y, rowText);
            canvas.drawText(String.valueOf(h.getReservasReporte()), 320, y, rowText);
            canvas.drawText(String.format(Locale.US, "%.2f", h.getMontoReporte()), 400, y, rowText);
            canvas.drawText(String.format(Locale.US, "%.1f%%", porcentaje), 490, y, rowText);

            y += 20;
            canvas.drawLine(40, y - 5, 555, y - 5, linePaint);
        }

        document.finishPage(page);

        File pdfFile = new File(getCacheDir(), "reporte_global_roomtrip.pdf");
        try {
            // try-with-resources: el archivo se cierra aunque writeTo falle (por ejemplo, sin espacio)
            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                document.writeTo(fos);
            }
        } catch (Exception e) {
            Log.e("ReportesActivity", "Error al generar el PDF", e);
            Toast.makeText(this, R.string.superadmin_pdf_error, Toast.LENGTH_LONG).show();
            return;
        } finally {
            document.close();
        }

        // Desde Android 11 resolveActivity() devuelve null aunque haya visor instalado, salvo que el
        // manifiesto declare <queries>. Por eso se intenta abrir y se atrapa el fallo (minSdk de la app: 34)
        try {
            Uri pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.w("ReportesActivity", "No hay ninguna app que abra PDF", e);
            Toast.makeText(this, R.string.superadmin_pdf_sin_visor, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            // getUriForFile lanza IllegalArgumentException si res/xml/file_paths.xml no cubre la ruta
            Log.e("ReportesActivity", "No se pudo compartir el PDF generado", e);
            Toast.makeText(this, R.string.superadmin_pdf_error, Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarError(Exception e) {
        Log.e("ReportesActivity", "Error de Firestore", e);
        Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_auditoria);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_hoteles) {
                startActivity(new Intent(this, HotelesActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_usuarios) {
                startActivity(new Intent(this, UsuariosActivity.class));
                return true;
            } else if (id == R.id.nav_auditoria) {
                startActivity(new Intent(this, AuditoriaActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}

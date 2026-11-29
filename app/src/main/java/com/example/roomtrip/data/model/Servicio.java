package com.example.roomtrip.data.model;

import com.google.firebase.firestore.DocumentId;

import java.util.ArrayList;
import java.util.List;

/** Servicio que ofrece un hotel (wifi, desayuno...). En Firestore: {@code hoteles/{hotelId}/servicios/{id}}. */
public class Servicio {
    @DocumentId
    private String id;
    private String descripcion;
    private String nombre;
    private String categoria; // Ej: "Alimentos", "Bienestar", "Limpieza", "Tours"
    private double precio;
    private boolean disponible;
    private boolean tieneCosto;          // RF-AH-04: false = servicio gratuito (wifi)
    private List<String> fotos = new ArrayList<>();  // URLs en Storage (hoteles/{hotelId}/servicio_*.jpg)

    public Servicio() {
    }

    public Servicio(String nombre, String categoria, double precio, boolean disponible) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.disponible = disponible;
        this.tieneCosto = precio > 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public boolean isDisponible() { return disponible; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public boolean isTieneCosto() { return tieneCosto; }
    public void setTieneCosto(boolean tieneCosto) { this.tieneCosto = tieneCosto; }
    public List<String> getFotos() { return fotos; }
    public void setFotos(List<String> fotos) { this.fotos = fotos != null ? fotos : new ArrayList<>(); }

    /** Si se cobra. Los servicios guardados antes del indicador solo tienen el precio. */
    public boolean cobra() {
        return tieneCosto || precio > 0;
    }
}

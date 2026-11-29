package com.example.roomtrip.data.model;


import com.google.firebase.firestore.DocumentId;

/** Habitación de un hotel. En Firestore: {@code hoteles/{hotelId}/habitaciones/{id}}. */
public class Habitacion {
    @DocumentId
    private String id;
    private int areaM2;
    private String tipo;
    private String capacidad;   // texto para mostrar, p. ej. "2 adultos, 1 niño"
    private int adultos;
    private int ninos;
    private double precio;
    private EstadoHabitacion estado;

    public Habitacion() {
    }

    public Habitacion(String tipo, String capacidad, double precio, EstadoHabitacion estado) {
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.precio = precio;
        this.estado = estado;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getAreaM2() { return areaM2; }
    public void setAreaM2(int areaM2) { this.areaM2 = areaM2; }

    public String getTipo() { return tipo; }
    public String getCapacidad() { return capacidad; }
    public double getPrecio() { return precio; }
    public EstadoHabitacion getEstado() { return estado; }

    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setCapacidad(String capacidad) { this.capacidad = capacidad; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setEstado(EstadoHabitacion estado) { this.estado = estado; }

    public int getAdultos() { return adultos; }
    public void setAdultos(int adultos) { this.adultos = adultos; }
    public int getNinos() { return ninos; }
    public void setNinos(int ninos) { this.ninos = ninos; }

    /** Guarda la capacidad por separado (RF-AH-03) y deja el texto que muestran las pantallas. */
    public void ponerCapacidad(int adultos, int ninos) {
        this.adultos = adultos;
        this.ninos = ninos;
        this.capacidad = textoCapacidad(adultos, ninos);
    }

    /** "2 adultos", "1 adulto, 1 niño", "2 adultos, 2 niños". */
    public static String textoCapacidad(int adultos, int ninos) {
        String texto = adultos + (adultos == 1 ? " adulto" : " adultos");
        if (ninos > 0) texto += ", " + ninos + (ninos == 1 ? " niño" : " niños");
        return texto;
    }
}

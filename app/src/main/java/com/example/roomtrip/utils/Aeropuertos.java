package com.example.roomtrip.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Aeropuertos comerciales del Perú, para elegir como destino el más cercano al hotel. Lógica pura. */
public final class Aeropuertos {

    public static final class Aeropuerto {
        public final String nombre;
        public final double latitud;
        public final double longitud;

        Aeropuerto(String nombre, double latitud, double longitud) {
            this.nombre = nombre;
            this.latitud = latitud;
            this.longitud = longitud;
        }
    }

    /** El primero es el predeterminado cuando el hotel todavía no tiene coordenadas. */
    private static final Aeropuerto[] LISTA = {
            new Aeropuerto("Aeropuerto Jorge Chávez", -12.0219, -77.1143),
            new Aeropuerto("Aeropuerto Velasco Astete (Cusco)", -13.5357, -71.9388),
            new Aeropuerto("Aeropuerto Rodríguez Ballón (Arequipa)", -16.3411, -71.5831),
            new Aeropuerto("Aeropuerto de Trujillo", -8.0814, -79.1088),
            new Aeropuerto("Aeropuerto de Chiclayo", -6.7875, -79.8281),
            new Aeropuerto("Aeropuerto de Piura", -5.2057, -80.6164),
            new Aeropuerto("Aeropuerto de Talara", -4.5766, -81.2541),
            new Aeropuerto("Aeropuerto de Tumbes", -3.5525, -80.3814),
            new Aeropuerto("Aeropuerto de Cajamarca", -7.1392, -78.4894),
            new Aeropuerto("Aeropuerto de Tarapoto", -6.5087, -76.3732),
            new Aeropuerto("Aeropuerto de Iquitos", -3.7847, -73.3088),
            new Aeropuerto("Aeropuerto de Pucallpa", -8.3779, -74.5743),
            new Aeropuerto("Aeropuerto de Jauja", -11.7832, -75.4733),
            new Aeropuerto("Aeropuerto de Ayacucho", -13.1548, -74.2044),
            new Aeropuerto("Aeropuerto de Juliaca", -15.4671, -70.1582),
            new Aeropuerto("Aeropuerto de Puerto Maldonado", -12.6136, -69.2286),
            new Aeropuerto("Aeropuerto de Tacna", -18.0533, -70.2758),
    };

    private Aeropuertos() {
    }

    public static String[] nombres() {
        String[] nombres = new String[LISTA.length];
        for (int i = 0; i < LISTA.length; i++) nombres[i] = LISTA[i].nombre;
        return nombres;
    }

    @Nullable
    public static Aeropuerto porNombre(@Nullable String nombre) {
        for (Aeropuerto a : LISTA) {
            if (a.nombre.equals(nombre)) return a;
        }
        return null;
    }

    /** El más cercano en línea recta (fórmula de haversine); sin coordenadas devuelve el predeterminado. */
    @NonNull
    public static Aeropuerto masCercano(@Nullable Double latitud, @Nullable Double longitud) {
        if (latitud == null || longitud == null) return LISTA[0];
        Aeropuerto mejor = LISTA[0];
        double menor = Double.MAX_VALUE;
        for (Aeropuerto a : LISTA) {
            double d = distanciaKm(latitud, longitud, a.latitud, a.longitud);
            if (d < menor) {
                menor = d;
                mejor = a;
            }
        }
        return mejor;
    }

    private static double distanciaKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * 6371 * Math.asin(Math.sqrt(h));
    }
}

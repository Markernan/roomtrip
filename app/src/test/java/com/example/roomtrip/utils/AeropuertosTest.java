package com.example.roomtrip.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** El destino del taxi gratuito es el aeropuerto más cercano al hotel. */
public class AeropuertosTest {

    @Test
    public void eligeElAeropuertoDeLaCiudadDelHotel() {
        assertEquals("Aeropuerto Jorge Chávez", Aeropuertos.masCercano(-12.1211, -77.0297).nombre); // Miraflores
        assertEquals("Aeropuerto Velasco Astete (Cusco)", Aeropuertos.masCercano(-13.5167, -71.9781).nombre);
        assertEquals("Aeropuerto Rodríguez Ballón (Arequipa)", Aeropuertos.masCercano(-16.3989, -71.5350).nombre);
    }

    @Test
    public void sinCoordenadasUsaElPredeterminado() {
        assertEquals("Aeropuerto Jorge Chávez", Aeropuertos.masCercano(null, null).nombre);
        assertEquals("Aeropuerto Jorge Chávez", Aeropuertos.nombres()[0]);
        assertNull(Aeropuertos.porNombre("Otro"));
    }
}

package com.example.roomtrip.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** RF-AH-03 (capacidad en adultos y niños) y RF-AH-04 (servicio con o sin costo). */
public class InventarioTest {

    @Test
    public void capacidadSoloAdultos() {
        assertEquals("1 adulto", Habitacion.textoCapacidad(1, 0));
        assertEquals("2 adultos", Habitacion.textoCapacidad(2, 0));
    }

    @Test
    public void capacidadConNinos() {
        assertEquals("2 adultos, 1 niño", Habitacion.textoCapacidad(2, 1));
        assertEquals("1 adulto, 3 niños", Habitacion.textoCapacidad(1, 3));
    }

    @Test
    public void ponerCapacidadGuardaLosNumerosYElTexto() {
        Habitacion h = new Habitacion();
        h.ponerCapacidad(2, 2);
        assertEquals(2, h.getAdultos());
        assertEquals(2, h.getNinos());
        assertEquals("2 adultos, 2 niños", h.getCapacidad());
    }

    @Test
    public void servicioGratuitoNoCobra() {
        Servicio wifi = new Servicio("Wifi", "General", 0, true);
        assertFalse(wifi.isTieneCosto());
        assertFalse(wifi.cobra());
    }

    @Test
    public void servicioConPrecioCobra() {
        Servicio desayuno = new Servicio("Desayuno", "Alimentos", 35, true);
        assertTrue(desayuno.isTieneCosto());
        assertTrue(desayuno.cobra());
    }

    @Test
    public void servicioAntiguoSinIndicadorCobraSiTienePrecio() {
        Servicio antiguo = new Servicio();   // como llega de Firestore, sin el campo tieneCosto
        antiguo.setPrecio(20);
        assertTrue(antiguo.cobra());
    }
}

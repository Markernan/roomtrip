package com.example.roomtrip.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Las fechas de estadía se guardan en ISO ({@code 2026-12-14}, que es como las ordena
 * Firestore) pero al usuario se le enseñan como {@code 14/12/2026}. Antes cada pantalla
 * pintaba el texto guardado tal cual, así que el cliente veía la fecha en ISO en sus
 * reservas mientras que en las opiniones salía en formato corto.
 */
public final class Fechas {

    private static final DateTimeFormatter CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Fechas() {
    }

    /** La fecha en dd/MM/yyyy, o {@code null} si falta o no se puede interpretar. */
    public static String cortaONull(String iso) {
        if (iso == null) return null;
        try {
            return LocalDate.parse(iso).format(CORTA);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** La fecha en dd/MM/yyyy, o tal como está guardada si no se puede interpretar. */
    public static String corta(String iso) {
        String corta = cortaONull(iso);
        if (corta != null) return corta;
        return iso != null ? iso : "";
    }
}

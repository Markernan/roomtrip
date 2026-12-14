package com.example.roomtrip;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Candado sobre {@code firestore.rules}: el teléfono nunca puede crear su propio perfil de taxista ya
 * aprobado. Las reglas no pueden consultar al portal web, así que un cliente modificado podría
 * declararse taxista habilitado y aceptar pedidos reales. La aprobación del portal se comprueba con la
 * API en cada inicio de sesión, y la de la app solo la escribe el Superadmin (regla de update).
 *
 * <p>Esta prueba lee el archivo de reglas tal cual se publica en la consola de Firebase.
 */
public class ReglasTaxistaTest {

    private static String reglas() throws IOException {
        // Las pruebas corren con el módulo app/ como directorio de trabajo
        File archivo = new File("../firestore.rules");
        assertTrue("No se encontró firestore.rules en " + archivo.getAbsolutePath(), archivo.isFile());
        return new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8);
    }

    /** El permiso de creación del propio perfil de taxista, hasta el ';' que lo cierra. */
    private static String permisoDeCrearTaxista() throws IOException {
        String texto = reglas();
        int rol = texto.indexOf("request.resource.data.rol == 'TAXISTA'");
        assertTrue("No se encontró el permiso de crear el perfil de taxista", rol > 0);
        int fin = texto.indexOf(';', rol);
        assertTrue("El permiso de crear el perfil de taxista no termina en ';'", fin > rol);
        return texto.substring(rol, fin);
    }

    @Test
    public void elTaxistaSoloPuedeCrearSuPerfilComoPendiente() throws IOException {
        assertTrue("El perfil de taxista debe nacer PENDIENTE",
                permisoDeCrearTaxista().contains("request.resource.data.estadoAprobacion == 'PENDIENTE'"));
    }

    @Test
    public void nadiePuedeCrearseUnPerfilDeTaxistaYaAprobado() throws IOException {
        assertFalse("Las reglas dejan que el propio usuario se cree un perfil de taxista APROBADO",
                permisoDeCrearTaxista().contains("APROBADO"));
    }

    @Test
    public void soloElSuperadminCambiaLaAprobacion() throws IOException {
        assertTrue("El usuario no debe poder editar su propio estadoAprobacion",
                reglas().contains("noToca(['rol', 'estado', 'estadoAprobacion'"));
        assertTrue("Debe existir la regla de update del Superadmin",
                reglas().contains("allow update: if esSuperadmin();"));
    }
}

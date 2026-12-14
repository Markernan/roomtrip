# Traspaso: cierre del proyecto (rama `cierre-final`)

Base: `fix-aprobacion-taxista` (arreglo de seguridad de Edusito), que a su vez parte de `firebase-crud`.
Estado: compila, **111 pruebas unitarias sin fallos**, `lintDebug` limpio, 3 pruebas de la Cloud Function.

## 1. Qué se hizo

| Tema | Cambio | Dónde |
|---|---|---|
| Taxi gratis siempre visible | El monto mínimo por defecto es **0** (el admin puede fijar uno, RF-AH-10) | `Hotel`, `DetalleHotelActivity`, `activity_checkout.xml` |
| Ubicación real del hotel | El Superadmin **debe marcar el hotel en el mapa** al registrarlo; se guardan latitud, longitud y dirección | `RegistrarHotelActivity`, `SelectorUbicacionHotel` |
| Recojo y destino del taxi | El pedido guarda el punto del hotel y el **aeropuerto más cercano** (preseleccionado, se puede cambiar) | `ServicioTaxi`, `CheckoutActivity`, `utils/Aeropuertos`, mapas |
| Sin simulación de pedidos | Se quitó el botón y la regla que permitía al taxista crear pedidos | `SolicitadoActivity`, `firestore.rules` |
| Perfil del taxista | Se completa con los datos del portal (nombres, apellidos, teléfono, placa, vehículo y las 2 fotos) | `PerfilTaxistaActivity`, `TaxistaApi` |
| Avisos con la app cerrada (RF-CL-05, RF-AH-06) | FCM en la app + Cloud Function (**falta desplegarla**) | `push/`, `functions/` |
| Datos de ejemplo fuera | Portada del admin, superadmin, valoraciones y reportes muestran datos reales | `InicioFragment`, `DashboardActivity`, `ValoracionesFragment`, `ReportesFragment` |
| Otros arreglos | La valoración del checkout venía marcada en 4 estrellas (se saltaba la obligatoriedad); horas falsas en el seguimiento; foto superpuesta en el perfil del taxista | layouts |

## 2. Qué se probó (emuladores de Firebase, API de taxistas real)

Registro de hotel con mapa · checkout con taxi (reserva de S/ 60) · taxi con **dos teléfonos a la vez**
(Buscando → Asignado → En camino → En traslado → Finalizado, el cliente lo ve en vivo) · QR (lectura simulada) ·
perfil del taxista · portada, checkouts, cobro, valoraciones y reportes del admin · panel del superadmin.

## 3. Qué falta (en este orden)

1. **Publicar `firestore.rules`** en la consola (cambiaron): `firebase deploy --only firestore:rules --project roomtrip-95ae6`.
2. **Desplegar la función** (necesita acceso al proyecto, plan Blaze):
   ```bash
   npm install -g firebase-tools
   firebase login
   cd functions && npm install && cd ..
   firebase deploy --only functions --project roomtrip-95ae6
   ```
   Probar: con la app del cliente cerrada (sin forzar detención), el admin procesa el cobro y debe llegar el aviso.
   **El envío real por FCM no se ha probado.** Hasta entonces RF-CL-05 y RF-AH-06 siguen "En progreso".
3. **Hoteles que ya existen:** el admin entra a *Configuración del hotel*, **marca el punto en el mapa**, pone el monto
   mínimo en **0** y sube 4 fotos. Sin esto conservan su mínimo anterior y el recojo se busca por dirección.
4. **Portal web (Edu, rama `web-taxis`):** el formulario no pide fecha de nacimiento ni domicilio, y la vista que la API
   entrega a la app no incluye DNI, nacimiento ni domicilio (a propósito: la credencial va dentro del APK). Si se quieren
   mostrar en la app, hay que cambiar el servicio y redesplegarlo.
5. **En un teléfono real:** leer un QR con la cámara y ver el mapa y los avisos.

## 4. Subir la rama

```bash
git add .gitignore app docs/TRASPASO-FINAL.md firebase.json firestore.rules functions gradle
git commit -m "cierre: coordenadas del hotel, taxi siempre visible, avisos FCM y datos reales"
git push -u origin cierre-final
```
Abrir un PR de `cierre-final` hacia `firebase-crud` (incluye el arreglo de `fix-aprobacion-taxista`).

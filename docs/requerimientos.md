# Lista de requerimientos — RoomTrip

> Lista creada para el Entregable 2 (01/09/2026). **Estados actualizados al 28/11/2026** para la presentación
> final: **41 Hecho** y **4 Parcial** de 45. La columna *Evidencia* indica dónde está implementado cada uno.

## Requerimientos funcionales

### Superadmin

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RF-SA-01 | Activar y desactivar administradores de hotel, taxistas y clientes | Hecho | `superadmin/UsuariosActivity`, `DetalleUsuarioActivity` (campo `estado` en `usuarios`) |
| RF-SA-02 | Registrar hoteles y asignar un administrador a cada uno | Hecho | `superadmin/RegistrarHotelActivity`: crea el hotel y la invitación `invitaciones/{correo}` del administrador |
| RF-SA-03 | Aprobar (habilitar) taxistas desde la app web | Hecho | Portal web de taxistas (Cloud Run); la app abre el portal desde el panel (`DashboardActivity`) |
| RF-SA-04 | Generar el reporte de reservas por hotel | Hecho | `superadmin/ReportesActivity`, `DetalleHotelReporteActivity` |
| RF-SA-05 | Consultar el visor de logs de eventos del sistema | Hecho | `superadmin/AuditoriaActivity` sobre la colección `logs` |

### Administrador de hotel

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RF-AH-01 | Registrar la ubicación del hotel y los lugares históricos cercanos | Hecho | `ConfiguracionHotelFragment` (dirección y lugares como texto); el cliente los ve en un mapa (`cliente/UbicacionHotel`) |
| RF-AH-02 | Subir fotos del hotel (mínimo 4) | Hecho | Firebase Storage: `ConfiguracionHotelFragment`, `FotosRepository`; no guarda con menos de 4 (`Hotel.FOTOS_MINIMAS`) |
| RF-AH-03 | Registrar habitaciones: tipo, capacidad (adultos y niños), tamaño en m² | Parcial | `InventarioFragment`, `Habitacion` (tipo, `areaM2`, precio). La capacidad es un solo texto: falta separar adultos y niños |
| RF-AH-04 | Registrar servicios: nombre, descripción, precio, imágenes y si tienen costo | Parcial | `InventarioFragment`, `Servicio` (nombre, descripción, precio). Faltan las imágenes y el indicador de si tiene costo |
| RF-AH-05 | Ver el estado del taxista: asignado / en camino a recoger / llegó al destino | Hecho | `adminhotel/TrasladosEnCursoFragment` lee `serviciosTaxi` en tiempo real |
| RF-AH-06 | Recibir la alerta de checkout y procesar el cobro de la tarjeta registrada | Parcial | `CheckoutsFragment`, `ReservaRepository.procesarCheckout`. La alerta es una notificación local: falta FCM |
| RF-AH-07 | Añadir cobros adicionales por daños (monto, motivo y observación) | Hecho | `CheckoutHabitacionFragment`: monto, motivo y observación (`Reserva.cobroAdicional*`) |
| RF-AH-08 | Reporte de ingresos por servicios adicionales, ordenado de menor a mayor | Hecho | `ReportesFragment` con `IngresoServicio.ordenarDeMenorAMayor` |
| RF-AH-09 | Responder los chats de clientes con reserva activa | Hecho | `adminhotel/ChatsFragment`, `ChatRepository` |

### Taxista

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RF-TX-01 | Autoregistrarse en la app web con todos sus datos y fotos | Hecho | Portal web de taxistas (rama `web-taxis`, desplegado en Cloud Run) |
| RF-TX-02 | Acceder a la app móvil una vez habilitado | Hecho | `LoginActivity.verificarTaxistaEnApi`: entra solo si la API lo da por aprobado |
| RF-TX-03 | Ver hoteles y pedidos disponibles | Hecho | `taxista/SolicitadoActivity` y `MapaPedidos` (pedidos y su hotel de recojo en el mapa) |
| RF-TX-04 | Aceptar un pedido, que deja de estar disponible para los demás | Hecho | Transacción `ServicioTaxiRepository.aceptarPedido` |
| RF-TX-05 | Registrar automáticamente su ubicación durante el servicio activo | Hecho | `RastreoUbicacionTaxista` cada 10 s y `UbicacionTaxistaService` (servicio en primer plano) |
| RF-TX-06 | Actualizar los estados del servicio | Hecho | `EnCaminoActivity`, `EnTrasladoActivity`, `ServicioTaxiRepository.avanzarEstado` |
| RF-TX-07 | Registrar FINALIZADO únicamente escaneando el QR del cliente | Hecho | `taxista/EscaneoActivity` con `zxing-android-embedded` |

### Cliente

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RF-CL-01 | Autoregistrarse y quedar habilitado automáticamente | Hecho | `cliente/RegistroActivity` y regla `create` de `usuarios` en `firestore.rules` |
| RF-CL-02 | Consultar hoteles, habitaciones, servicios, disponibilidad y valoraciones | Hecho | `HomeActivity`, `BuscarHotelActivity`, `DetalleHotelActivity` |
| RF-CL-03 | Reservar con tarjeta de crédito o débito (simulada) | Hecho | `PagoReservaActivity` (pago simulado) y transacción de `ReservaRepository` |
| RF-CL-04 | Hacer checkout y registrar valoración y observaciones obligatorias | Hecho | `cliente/CheckoutActivity` |
| RF-CL-05 | Recibir notificación cuando se le hace el cobro | Parcial | `cliente/notificaciones/AvisosCobro`: llega con la app abierta. Falta FCM para recibirla con la app cerrada |
| RF-CL-06 | Ver el historial de sus reservas | Hecho | `cliente/MisReservasActivity` |
| RF-CL-07 | Chat privado con el hotel entre la confirmación de la reserva y el fin del checkout | Hecho | `cliente/ChatActivity`, `ChatRepository` |
| RF-CL-08 | Solicitar el taxi gratuito al aeropuerto si la reserva alcanza el monto mínimo | Hecho | `CheckoutActivity` (monto mínimo del hotel) y `BuscandoTaxistaActivity` |
| RF-CL-09 | Ver datos, vehículo, valoración y ubicación del taxista en un mapa | Hecho | `SeguimientoTaxiActivity`: mapa en tiempo real y datos de la API (vehículo, placa, valoración) |
| RF-CL-10 | Recibir el QR del hotel y mostrarlo al llegar | Hecho | `cliente/MostrarQrActivity` |
| RF-CL-11 | Calificar al taxista al finalizar el servicio | Hecho | `SeguimientoTaxiActivity` → `POST /api/calificaciones` |

### Reglas transversales

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RF-GN-01 | Una habitación no puede tener reservas de distintos clientes con períodos superpuestos | Hecho | Candados `ocupaciones/hab_*` en la transacción de `ReservaRepository` |
| RF-GN-02 | Un mismo cliente no puede tener reservas con fechas de alojamiento superpuestas | Hecho | Candados `ocupaciones/cli_*` en la transacción de `ReservaRepository` |
| RF-GN-03 | Login único: tras autenticar se resuelve el rol y se navega al flujo correspondiente | Hecho | `login/LoginActivity` (FirebaseUI y rol en `usuarios/{uid}`) |
| RF-GN-04 | Los mensajes de chat persisten con fecha y hora | Hecho | Subcolección `reservas/{id}/mensajes` con fecha |

## Requerimientos no funcionales

| ID | Requerimiento | Estado | Evidencia |
|---|---|---|---|
| RNF-01 | Las contraseñas nunca se almacenan en texto plano | Hecho | Firebase Authentication; la app no guarda contraseñas |
| RNF-02 | Las operaciones están restringidas según el rol autenticado | Hecho | `firestore.rules` y `storage.rules` por rol |
| RNF-03 | Un cliente solo accede a sus propios datos | Hecho | `firestore.rules`: cada cliente lee solo sus documentos |
| RNF-04 | El sistema registra los eventos relevantes en logs consultables por el Superadmin | Hecho | `utils/RegistroEventos` → colección `logs` |
| RNF-05 | La ubicación del taxista se actualiza periódicamente durante un servicio activo | Hecho | Cada 10 s en `serviciosTaxi/{id}.ubicacionTaxista`, también con la pantalla apagada |
| RNF-06 | Si la API de taxistas está caída, la app lo informa sin afectar el resto del sistema | Hecho | `ApiException.esNoDisponible` y aviso en login y seguimiento (`tvAvisoApi`) |
| RNF-07 | La app móvil es Android nativa en Java, con versión mínima Android 14 (API 34) | Hecho | Java, `minSdk 34` en `app/build.gradle` |
| RNF-08 | La persistencia de la app principal es una base de datos NoSQL | Hecho | Cloud Firestore |
| RNF-09 | La app móvil no accede directamente a la base de datos del sistema de taxistas | Hecho | La app usa solo la API REST (`data/api`, Retrofit) |

## Estado de la implementación al 28/11/2026

Los cuatro roles funcionan de punta a punta sobre Firebase (Authentication, Cloud Firestore y Storage), con
Google Maps para el taxi y la ubicación del hotel, y la API de taxistas en Cloud Run consumida con Retrofit.
El flujo completo cliente → checkout → taxi → finalizado se probó el 17/11/2026 con dos emuladores (ver
[`avance-lab7.md`](avance-lab7.md)).

| Requerimiento | Qué falta |
|---|---|
| RF-AH-03 | Guardar la capacidad como adultos y niños por separado (hoy es un solo texto) |
| RF-AH-04 | Imágenes de cada servicio e indicador de si tiene costo |
| RF-AH-06, RF-CL-05 | Notificaciones entre dispositivos con FCM: hoy la alerta de checkout y el aviso de cobro solo llegan con la app abierta |

Otros pendientes que no cambian el estado de un requerimiento:

- La aprobación del taxista se hace en el portal web y también en la app; lo ideal es que el portal la escriba en Firestore.
- El administrador escribe la ubicación del hotel como texto; un selector en el mapa sería más cómodo.
- Falta leer un QR real con la cámara de un teléfono (en el emulador se usa la lectura simulada de depuración).

---

## Versión para Excel

El archivo [`requerimientos.csv`](requerimientos.csv) contiene los mismos 45
requerimientos en formato tabular, listo para abrir en Excel.

- Separador: **punto y coma** (`;`), que es el separador de lista por defecto en Excel
  en español. Basta con abrirlo con doble clic.
- Codificación UTF-8 con BOM, para que las tildes y las eñes se vean correctamente.

### Columnas

| Columna | Para qué sirve |
|---|---|
| ID | Trazabilidad con el enunciado. `RF-<ROL>-<NN>` y `RNF-<NN>` |
| Módulo | Agrupación funcional (M1 a M10). Permite filtrar y hacer subtotales |
| Actor | Rol que ejecuta el requerimiento |
| Tipo | Funcional / No funcional |
| Requerimiento | Enunciado en una línea |
| Criterio de aceptación | Cómo se comprueba que está cumplido |
| Prioridad | Alta / Media |
| Entregable objetivo | En qué laboratorio se implementa |
| Depende de | ID del requerimiento previo. Define el orden de trabajo |
| Estado | Pendiente / En progreso / Hecho |
| Mockup | Si el mockup ya existe en Figma |

### Distribución

| Módulo | Requerimientos |
|---|---|
| M1 Autenticación | 4 |
| M2 Gestión de usuarios | 3 |
| M3 Catálogo | 5 |
| M4 Reservas | 4 |
| M5 Pagos y cobros | 3 |
| M6 Checkout y valoraciones | 1 |
| M7 Chat | 3 |
| M8 Taxi | 10 |
| M9 Reportes y logs | 3 |
| M10 Calidad (no funcionales) | 9 |
| **Total** | **45** |

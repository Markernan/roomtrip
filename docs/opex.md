# Costo total de la solución (OPEX) — RoomTrip

> Actualizado al 28/11/2026 con los servicios que la app usa de verdad (ver [`arquitectura.md`](arquitectura.md)).
> Los precios son **valores de referencia** del plan Blaze de Firebase y de Google Cloud en `us-east1` /
> `us-central1`: hay que confirmarlos en las páginas de precios de cada proveedor antes de la entrega final.

## 1. Supuestos de dimensionamiento

| Parámetro | Escenario del curso | Escenario de producción |
|---|---|---|
| Hoteles registrados | 10 | 200 |
| Clientes activos / mes | 50 | 20 000 |
| Reservas / mes | 100 | 8 000 |
| Servicios de taxi / mes | 50 | 3 000 |
| Duración media de un traslado | 30 min | 30 min |
| Fotos de hotel almacenadas (~400 KB c/u) | 100 (~40 MB) | 6 000 (~2,4 GB) |
| Fotos de perfil (~100 KB c/u) | 50 (~5 MB) | 20 000 (~2 GB) |
| Taxistas registrados en la web | ~30 | 500 |

## 2. De dónde salen las operaciones

- **Ubicación del taxista:** 1 escritura cada 10 s mientras dura el servicio, unas **180 escrituras por
  traslado** de 30 min, y una lectura por cada una en el teléfono del cliente. Es el rubro que más crece.
- **Reservas:** ~20 escrituras por reserva (la reserva, los candados de `ocupaciones` por noche, el
  checkout y unos 10 mensajes de chat).
- **Navegación del cliente:** ~200 lecturas por cliente al mes (hoteles, habitaciones, servicios, reservas).
- **Fotos:** se descargan al ver un hotel; se asumen 20 fotos vistas por cliente al mes, en miniatura (~150 KB).

| Escenario | Escrituras Firestore / mes | Lecturas Firestore / mes | Descarga de Storage / mes |
|---|---|---|---|
| Curso | ~15 000 (≈ 500 / día) | ~25 000 (≈ 800 / día) | < 1 GB |
| Producción | ~800 000 (≈ 27 000 / día) | ~5 000 000 (≈ 167 000 / día) | ~60 GB |

## 3. Costos mensuales

| Servicio | Proveedor | Plan | Cuota sin costo | Curso (USD) | Producción (USD) | Cálculo de producción |
|---|---|---|---|---|---|---|
| Authentication (correo y Google) | Firebase | Blaze | 50 000 usuarios activos / mes | 0.00 | 0.00 | 20 000 usuarios, dentro de la cuota |
| Cloud Firestore | Firebase | Blaze | 50 000 lecturas, 20 000 escrituras / día y 1 GiB | 0.00 | ≈ 2.50 | Excedente: ~3,5 M lecturas × 0,06 / 100 000 + ~210 000 escrituras × 0,18 / 100 000 |
| Storage (fotos) | Firebase | Blaze | 5 GB almacenados y 1 GB / día de descarga | 0.00 | ≈ 3.60 | ~4,4 GB almacenados (dentro de la cuota); descarga excedente ~30 GB × 0,12 / GB |
| Cloud Messaging | Firebase | — | Sin costo | 0.00 | 0.00 | Aún no se usa (pendiente) |
| Maps SDK for Android | Google Maps Platform | — | Sin costo en la app móvil | 0.00 | 0.00 | Los mapas dinámicos del SDK móvil no se cobran |
| Geocodificación de direcciones | Android (`Geocoder`) | — | Servicio del teléfono | 0.00 | 0.00 | No usa la Geocoding API de pago |
| `taxi-service` (4 servicios) | Google Cloud Run | Free tier | 2 M solicitudes / mes | 0.00 | 21.00 – 168.00 | Ver nota 1 |
| MongoDB de `taxi-service` | MongoDB Atlas | M0 / M10 | 512 MB (M0) | 0.00 | Incluido arriba | Ver nota 1 |
| Fotos de taxistas | Cloudinary | Free | 25 créditos / mes | 0.00 | 0.00 | 500 taxistas × 3 fotos |
| Dominio | — | — | — | 0.00 | 0.00 | Se usan las URL de Cloud Run |
| **Total mensual** | | | | **0.00** | **≈ 27 – 174** | |

## 4. Costo anual proyectado

| Escenario | Mensual (USD) | Anual (USD) |
|---|---|---|
| Curso | 0.00 | 0.00 |
| Producción | ≈ 27 – 174 | ≈ 324 – 2 088 |

Casi todo el costo de producción viene de mantener encendidos los servicios de `taxi-service` en Cloud
Run; la parte de Firebase se queda en unos **USD 6 al mes**.

## 5. Observaciones

1. Las filas de `taxi-service` provienen de `docs/DESPLIEGUE.md` de la rama `web-taxis` (sección OPEX),
   que estima USD 0.00 para el escenario del curso (5 desarrolladores, unas 30 solicitudes de taxista) y
   entre USD 21 y USD 168 al mes para producción (500 taxistas activos): el rango depende de si los
   servicios escalan a cero o mantienen instancias mínimas encendidas.
2. **Por qué Firestore y no Realtime Database para la ubicación:** la escritura cada 10 s solo ocurre
   durante un traslado. Incluso en producción son ~18 000 escrituras al día, dentro de la cuota diaria
   de Firestore, así que una segunda base de datos no se justifica.
3. **Rubro a vigilar:** la descarga de fotos. Si crece, conviene guardar miniaturas además de la foto
   original. La caché de imágenes de la app ya evita descargar dos veces la misma foto.
4. Los montos excedentes son estimaciones del equipo a partir de los supuestos de la sección 1, no
   facturas reales: durante el curso el consumo se mantuvo dentro de las cuotas sin costo.

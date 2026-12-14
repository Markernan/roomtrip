# Anexo: tareas de RoomTrip asistidas por IA

**Herramienta:** Claude Code (Anthropic). Especificación técnica de las tareas trabajadas con su apoyo.

## 1. Requerimientos y arquitectura

1. Generar la estructura base de RoomTrip (sistema móvil de reservas hoteleras) y la secuencia de comandos Git para inicializar y publicar el repositorio.
2. Elaborar una matriz de requerimientos agrupada por rol, con objetivo, entregable y laboratorio asociado.
3. Depurar las dependencias entre requerimientos para que cada entregable sea coherente y verificable.
4. Analizar el ERS, identificar requerimientos de alta complejidad o redundantes y proponer su replanteamiento.
5. Documentar el contexto, las decisiones y el estado del proyecto para su continuidad en otro equipo.
6. Evaluar cómo aplicar una arquitectura de microservicios al sistema.

## 2. Interfaz y flujo del cliente

7. Adaptar a Android el diseño de referencia de Figma para el flujo del rol cliente.
8. Verificar la congruencia de la navegación entre pantallas, incluido el retorno desde el chat con el hotel.
9. Diagnosticar errores de compilación y validar el *build* con Gradle después de cada cambio.
10. Comparar Java y Kotlin para el desarrollo Android y sus implicancias en una migración futura.
11. Ajustar la disposición de controles para evitar solapamientos con la barra de estado y el *notch*.
12. Incorporar el registro de clientes sin alterar la autenticación de los demás roles.

## 3. Integración y control de versiones

13. Trabajar sobre una rama de integración, limitando los cambios al módulo cliente.
14. Definir la estrategia de ramas y *pull requests* para integrar el trabajo del equipo.
15. Analizar los cambios remotos e identificar solapamientos con los propios antes de fusionar.
16. Documentar la puesta en marcha del proyecto en otras computadoras.

## 4. Persistencia local y módulo cliente

17. Implementar la persistencia local del cliente y verificar su contenido mediante `adb` sobre `SharedPreferences`.
18. Completar y probar las funcionalidades del rol cliente sin modificar el módulo del administrador de hotel.
19. Corregir la presentación de datos en las pantallas del cliente y definir el guion de pruebas.

## 5. Firebase y servicios

20. Integrar Firebase (Authentication, Firestore y Storage) en la aplicación Android.
21. Configurar `google-services.json` y las huellas SHA del proyecto.
22. Diagnosticar permisos de acceso y publicar las reglas de seguridad de Firestore y Storage.
23. Integrar la API de taxi y gestionar sus credenciales fuera del control de versiones.
24. Verificar el funcionamiento del mapa en el flujo de traslado.

## 6. Verificación y cierre

25. Auditar el flujo de solicitud de taxi de extremo a extremo: checkout, asignación, seguimiento del estado y finalización, con emuladores de cliente y taxista.
26. Permitir que el taxi se muestre siempre en el checkout, con un monto mínimo configurable de 0 por defecto.
27. Registrar latitud y longitud del hotel mediante un selector en mapa y preseleccionar el aeropuerto más cercano con la fórmula de Haversine.
28. Sincronizar en el perfil del taxista los datos disponibles en la API del portal web.
29. Retirar la simulación de pedidos y restringir en las reglas de Firestore la creación de servicios a clientes con reserva propia.
30. Implementar avisos con Firebase Cloud Messaging y Cloud Functions para cobro y checkout.
31. Sustituir datos fijos de los paneles por consultas reales: ocupación, ingresos, valoraciones y checkouts pendientes.
32. Ejecutar pruebas unitarias y *lint*, y elaborar el documento de traspaso con los pendientes de despliegue.
33. Revisar qué archivos de configuración pueden versionarse sin exponer credenciales.

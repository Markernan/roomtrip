# Uso de IA en RoomTrip

Herramienta: **Claude Code** (Anthropic).

Estos son los prompts escritos desde una sola computadora del equipo, tal como se enviaron (con sus errores de tipeo). Se omitieron claves, correos, teléfonos, contenido pegado y logs; los textos largos están recortados. No incluye el uso de IA de otros integrantes.

## Requerimientos y planificación

1. *(2026-08-23)* # RoomTrip Sistema de gestión de reservas de alojamiento en hoteles vía aplicación móvil. Proyecto del curso 1TEL05 — Servicios y Aplicaciones para IoT, Ingeniería de las Telecomunicaciones, PUCP. Semestre 2026-2. ## Contexto rápido Son **dos aplicaciones** con **dos persistencias separadas**: 1. **App móvil Android nativa** (Java) — usada por los 4 roles del sistema. 2. **App web de gestión de taxistas** — expone una API REST que consume la app móvil. Restricción dura del enunciado: la app móvi […]
2. *(2026-08-23)* ya dale, entonces creame la carpeta y tenlo lista, y me das los comandos para crearme el repo, y pushearlo
3. *(2026-08-23)* muevelo al escritorio
4. *(2026-08-23)* hay algo malo, en contribuidores del repositorio de github sale claude, no quiero que salga eso, quitalo o creo otro repo para pushearlo
5. *(2026-08-23)* ya lo quitaste? creare otro repo con el mismo nombre y borrare ese, para que no salga claude como contribuidor, avisame si ya lo quitaste en si para poder crear el nuevo repo y pushearlo
6. *(2026-08-23)* okey ahora separame los requerimientos que piden primer entregable para poder pensar como hacer el excel de requerimientos que piden para el primer entregable
7. *(2026-08-23)* okey, necesito que los ordenes de forma mas bonita y acomodada agrupandolo por roles, entregable objetivo y demas, hazlo en excel no lo hagas en csv ya que se ve antiestetico y es un excel de requerimienrtos que usaremos durante todo el proyecto asi que debe verse bien y completo
8. *(2026-08-23)* quitale lo de depende de tal requerimiento porque esta mezclado de algunos requerimientos de lab 4 dependen de requerimientos del lab 6 y seria extraño para los demas guiarse que entregar para ese entregable, ademas quitale lo de mockups si o no porque el excel de requerimientos lo entregare al profesor que revisara todo y nos delatara si hay cosas que no estan hechas o entregadas, por lo mismo creo que la seccion de requerimnetos por entregable seria mejor que la quites porque si no si nos falt […]
9. *(2026-08-23)* listo ya cerre los excel, pon el excel de requerimientos, no creo que necesites verificar las formulas pero hazlo rapidamente, y no toques csv que no lo usare para nada solo seran tockens perdidos
10. *(2026-08-23)* dale una ultima revisada a los requerimientos, por entregable y demas, y si esta todo bien, genera la version para entregar al profesor
11. *(2026-08-23)* okey ya cerre el excel, actualizalo y revisa todo los entregables por lab y asi si esta todo bien ya para enviar a mis compañeros y al profesor los excel que correspondan
12. *(2026-08-23)* listo ya cerre el excel de entrega actualizalo y revisa bien los rquerimientos y por lab si todo esta bien no te fijes los mockups eso ya nos encargamos de veerrifciar cual queda pendiente o completado nosotro
13. *(2026-08-23)* okey antes de enviarlo y todo, revisa por ultima vez bien los requerimientos lo que se plantea y todo ello para que puedas asegurarte que todo ya esta contemplado en el excel y lo podamos enviar, quiero decirte que tambien no llenes de requerimientos que no piden en el excel SOLO LOS QUE PIDEN, sobre todo para el excel de entrega ya que el profe puede guiarse de ese y si ve algo que no es tan esencial o urgente o lo que sea para ese entregable y lo ve como que flata puede ser peor para nosotros  […]
14. *(2026-08-24)* okey, cuando me referia a demasiados requerimientos no me referia a la pestañ ade entrega por laboratorio que no esta en el enttergable porque te idje que la quites, si no en todos lso requerimientos en general hay demaisados por rol y creo que el profesor puede rastrear con eso si alguno falta o asi, pero si dices que esta bien bueno, por mi mejor seria que me quede con solo lo directo o necesario para sacar una buena nota y pasar bien con mi grupo
15. *(2026-09-01)* ERS — Sistema de Gestión de Reservas de Alojamiento en Hoteles Versión 1.0 1TEL05 · PUCP 2026-2 · Laboratorio 0891 — Grupo 3 Página 1 de 30 PONTIFICIA UNIVERSIDAD CATÓLICA DEL PERÚ Facultad de Ciencias e Ingeniería Especialidad de Ingeniería de las Telecomunicaciones ESPECIFICACIÓN DE REQUISITOS DE SOFTWARE Documento ERS · IEEE 830 / ISO-IEC-IEEE 29148:2018 Sistema para la Gestión de Reservas de Alojamiento en Hoteles vía Aplicación Móvil 1TEL05 — Servicios y Aplicaciones para IoT Ciclo 2026-2 · […]
16. *(2026-09-01)* pero fijate si porque tiene tantos requerimientos mas y cual de esos son muy demandantes o excesivos para remarcarlos o cuales si estan bien
17. *(2026-09-01)* pasa todo el contexto a un md o algo para que mi claude code de mi laptop sepa que hacer o donde continuar sin perderse del contexto
18. *(2026-09-01)* al parecer si usaremos microservicios aunque no se exactamente comoo en que si puedes decirme o damre una idea seria genial agregalo tmb al md pero no comiteees nada o hafgas algo en el git
19. *(2026-09-14)* ya le pase el traspaso manualmente al contexto de linux, no es necesario subirlo o pushearlo le pase lo del traspaso md, lo de lista de rquerimeintos tmapoco es necesario subirlo al git ya lo presentamos, ahora si, para el sigueinte entregablke nos pedian los visuales adaptar lo de los mockups a visuales de android studio, supongo que para ya tener todo los visuales en la aplicacion y ver como es el flujo usando la app, asi que encargate de pasar los mockups (toda la parte de clientes) exactamen […]

## Vistas y flujo del cliente (Android)

20. *(2026-09-14)* conectate rapidamente por claude rc para grstionar el claude code desde mi celular
21. *(2026-09-14)* dime si puedes acceder: https://www.figma.com/design/YajFQOT8mPqHE8bp0PBq9a/Travel---Hotel-Booking-Light-Mobile-App--Community-?node-id=0-1&t=a6Ulj21U6sVs0Nib-0 e identificas todas las vistas de cleinte, y si puedes pasarlas al android studio, ahora no tengo instalado el android studio pero si puedes hacerlo tu y probarlo por tu cuenta y verificar lo que avanzas las vistas que avanzas y que concuerden perfectamente con los mockups y verificas que el flujo se cumple en tus visuals y todo eso para […]
22. *(2026-09-14)* pero ahi se ve el flujo de usuario/cliente de roomtrip, puedes ver eso no? eso es l oque te pìdo que adaptes a android studio, dice roomtrip en el login https://www.figma.com/design/YajFQOT8mPqHE8bp0PBq9a/Travel---Hotel-Booking-Light-Mobile-App--Community-?node-id=0-1&t=a6Ulj21U6sVs0Nib-1 ignora el nombre del link fijate en las imagenes, si puedes tenerr el codigo fuente de todo eso y adaptarlo no? dilo
23. *(2026-09-14)* pero ya te pase todo ahi revisa
24. *(2026-09-14)* ya instale android studio con sus assets por se acaso
25. *(2026-09-14)* okey una vez veas como vas avanzando verifica que la vista esta bien lista y el flujo es congruente con lo que tenemos y esta todo funcuionando correctmaente
26. *(2026-09-14)* okey unos puntos, verifica si hay algo que omtiste porque falta un boton en el chat con el hotel, para volver a la pestaña de atras, y no dice ver detalles en los hoteles recomendados, y no salen mas solo el de miraflores pero no salen los otros, ademas faltan las vistas de cuando ya te hospedaste y vas ahacer el checkouyt en la apliacion, donde pones el nuimero de estrellas, y solicitas el taxi gratis que te deja la app, falñta la vista de buscando taxi, y el mapa, y el mostrar qr, ademas no se […]
27. *(2026-09-14)* me sale error cuando compilo, siempre revisa y ciomplica cuando hagas cambios: ~\Desktop\roomtrip\android-app\app\src\main\java\com\roomtrip\app\cliente\MisReservasActivity.java:30: error: constructor ReservaAdapter in class ReservaAdapter cannot be applied to given types; rv.setAdapter(new ReservaAdapter(reservas, hotel -> ^ required: List&lt;Hotel>,OnContactarListener,OnCheckoutListener found: List&lt;Hotel>,(hotel)->s[...]ass)) reason: actual and formal argument lists differ in length Fix with AI
28. *(2026-09-14)* ya listo, ahora pusheo mi avance al github, creo una rama llamada ramaMark rama vistas o que
29. *(2026-09-14)* no hagas nada ni comitees
30. *(2026-09-14)* nono, pasame los comandos si quieres pero de github no toques nada
31. *(2026-09-14)* no quiero tener esa rama, yo creare mi rama cliente para avanzar ese rol ahi
32. *(2026-09-14)* no la tengo creada, con que se crea, no es git switch -c cliente y ya en la rama git add git comit git push o como es
33. *(2026-09-14)* okey ahora ya lo pushee a cliente, como lo llevo a main
34. *(2026-09-14)* sale eso, como lo quito o ya no se puede , salio eso en la conversion de merged de vistas de cliente
35. *(2026-09-15)* responde rapidamente que usa el app, kotilin? que api o que bersion dime rapido
36. *(2026-09-15)* o sea usa java en vez de kotlin, eso no es peor para posterior a lo largo del desarrollo del proyecto?
37. *(2026-09-15)* pero o sea, se puede hacer lo mismo en java que en kotlin no? y en el futuro podemos cambiar nuestra app a kotlin no?

## Integración de ramas

38. *(2026-09-28)* listo hubo actualizaciones crearon una nueva rama integracion donde unieron todol oque tenia en mi rama y los demas para hacer el poryecto nos dieron feedback pero eso veremos despeus, revisa el github las ramas los cambios y todo eso y ahora te digo, porque estamos para el entregable 3 donde nos piden data de recycler view y eso ahi revisaque debes hacer y con cuidado hazlo
39. *(2026-09-28)* tu haz lo mejor que te parezca
40. *(2026-09-28)* pero no trabajes en main trabaja en la rama integracion que esta unificado
41. *(2026-09-28)* enfocate en cliente de integracion, que es mi parte
42. *(2026-09-28)* lo demas dejalo que ellos arreglen
43. *(2026-09-28)* solo haz cliente por ahora
44. *(2026-09-28)* no entiendo, entraste a la caprtea roomtrip y te moviste con github a la rama integracion y ahi hiciste los cambios no ? o trabajaste con los archivos que estan en roomtrip que estan con mi rama cliente?
45. *(2026-09-28)* pero deberia correr ya, creo que tu lo malograste, vuelve a jalar el integracion del github y cmabia solo cliente no toques otra cosa
46. *(2026-09-28)* The app was quit while you were working. Please continue from where you left off.
47. *(2026-09-28)* okey ahora dice que se corrigio en una rama buena-integracion, verifica que este todo bine
48. *(2026-09-28)* se va aperder el contexto en docs esta el contexto por si se llega a perder, esta en docs lo neceseario o preguntame si algo te falto entendert, [contenido pegado omitido] me salioi eso
49. *(2026-09-28)* por ahora nada del traspaso caundo pierdas el contexto digo yo te indico, pero ahora que pasa con mi esto porque no corre
50. *(2026-09-28)* tu no puedes editarlo o arreglarlo desde ahi? o yo debio hacerlo porque pongo apply y me sale el mismo errror
51. *(2026-09-28)* okey listo ya cargo, deja lo necesario en docs para que los demas puedan correrlo normal en sus computadoras algo pequeño pero despues hazlo, ahora necesito que avances mi parte de cliente para este entregable y lo pruebes a ver si todo esta bien
52. *(2026-09-28)* si es simple y no rompe ninguna logica al resto de logins, crea la parte ahi que dice registrarse o como lo veas respetando los colores formato diseño y etc que ya se tiene usando de referencia lo que se tiene y ya
53. *(2026-09-28)* el boton de atras esta muy arriba junto a la imagen como que chocan con el notch o el esto de notificaiciones y no puedo retroceder verfifiquen eso y corrigelo en las vistas que sucede para que este todo uniformizado al menos d mi parte cliente
54. *(2026-09-28)* dame los comandos para subirlo a la rama integracion buena
55. *(2026-09-29)* okey, ahora, para este entregable, como pruebo lo que piden, que debo probar en este el flujo los datos como confirmo que esta hecho

## Persistencia local y parte de cliente

56. *(2026-10-20)* ok hoy es el siguiente entregable, al parecer segun lkos chcios estaban trabajdno en la rama edusitos version, entra ahi mira que tienen si todo lo que han avanzado esta bien y si concuerda y dspues vamos con mi aprte de cliente para este entregable
57. *(2026-10-20)* no cambiaste nada de los otros no? solo que compile bien y siga como estaba, solo debo avanzar mi parte de clientes
58. *(2026-10-20)* que es lo que me corresponde
59. *(2026-10-20)* es mejor presentar mi parte en otra rama? o deberia ser mejor en una rama todo? porque toca local storage y todo eso, que signifdica eso que todos debemos usar la misma base de datos no?
60. *(2026-10-20)* sisi porfa, hazlo como mejor sea y mas limpio para integrarlo bien y asi pueda terminar rapido
61. *(2026-10-20)* avanza la parte de cleintes y pruebalo que todo slaga bien
62. *(2026-10-20)* [salida de terminal omitida]
63. *(2026-10-20)* mejor lo arreglo yo, me dieron permiso ya, arreglalo para que todo se muestre bien y ya solo quedaria la parte de wiilliam
64. *(2026-10-20)* en admin de hotel no lo toques porque ese es de william por ahora, solo verifica que lo que ya estaba superadmin taxista y el mio cliente funcionan y ya
65. *(2026-10-20)* ya subi, ahnora que faltaria, nada np?
66. *(2026-10-20)* integra el pr, no se como hac erlo o dame los comandos exactos para ahcerlo
67. *(2026-10-20)* listo ya esta, hice la opcion A [contenido pegado omitido] ahoria que quedaria probar lonomas?
68. *(2026-10-20)* okey, ahora como pruebo mi parte? cuales son los datos que debo ingresar en inicio o que debo mostrarle al profesor para que todo el avance de sotrage local este cubierto

## Avance con Firebase

69. *(2026-11-03)* te queda poco porcentaje de tokens no se porque te acabas rapido quiero que hagas el avance de firebase del proyecto roomtrip ahora uniendo a firebase y eso pero tengo miedo que muera tu sesion o tus tokens ante sde terminar
70. *(2026-11-03)* no es del lab, es basando lo que pide el proyecto revisa lo que pide o dime si no lo dice en algun lado para pasartelo
71. *(2026-11-03)* cual es la manera mas rapida que lo hagas y sin quedarme sin tokens? que sea la misma no? entonecs hazlo ahi, si quieres ahorrar tokens o pasos, hay una version en descargas en documento de gabriel que ya ha avanzado la parte de firebase (creo) si te ayuda eso genial si no tu mismo ve como hacerlo de forma rapida y que funcione todo lo que piden por ahora nomas porque tenemos pocos tokens, creo que puedes usar los tokens de sesion en nube o github y asi economizar si no, pero bueno tu decide cua […]
72. *(2026-11-03)* NO ES DEL LAB6 ES DEL AVANCE
73. *(2026-11-03)* no hagas la opcion de entrar a google que te consume demasiados tokens dime que necesitas ver y yo lo busco o creo o hago tu encargate solo del avance de roomtrip que todo este listo para que yo lo conecte

## Firebase, Storage y taxi

74. *(2026-11-17)* ya registre el sha y agregue el google service, lo del key api taxi y password qauien lo tiene? no loviste en el local properties de ,os avances de los chicos? pq deberia pedirlo? eva dice En el Firebase lo pueden hacer yo ya agregue en el firebase a [correo omitido] SixSeven123. eso es esuficiente? , lo demas de foregorund servie tambien completalo ya temrina todo lo que falta y dime qyue mas te falta para pedir o terminarlo
75. *(2026-11-17)* supuesta,mente ya esta aprobado el taxista en la web [contenido pegado omitido] en firebase ya esta aprobadav no? cuando la agregue a la lista de usuarios o como la pruedes priobar
76. *(2026-11-17)* pero hazlo tu pruebalo tu porque me pides a mi
77. *(2026-11-17)* @"~\Downloads\debug.keystore" @"~\Downloads\LEEME.txt" [contenido pegado omitido]
78. *(2026-11-17)* okey, fijate que algn ya pusheo en la rama asi que fijate que avanzo y que cosas cubren o sustituyen las tuyasm, ademas que debno hacer en firebase storage o fcm para ya tenerlo
79. *(2026-11-17)* me salio esto en el storage, puedo darle permiso o rol? o solo eva puede no entiendo porque en storage parae l usuario yo mismo le podia dar permiso creo que si tengo ese poder no?
80. *(2026-11-17)* ya le pedi a eva, izquierda es lo que me sale a mi, y derecha a ella y me dice;: [contenido pegado omitido] Foto Elimino esa regla y pego lo que me diste
81. *(2026-11-17)* ya esta, ya estan puesta en reglas
82. *(2026-11-17)* en firestore las reglas estan, entra a la app y prueba de una evz
83. *(2026-11-17)* prueba con las conteraseñas reles tienes nuestra autorizacion
84. *(2026-11-17)* que falta probar ahora
85. *(2026-11-17)* al parecer osamita me dijo: [contenido pegado omitido] ya pusheo dijo, a verr fijate como esta para terminar de unir y ya terminar el avance de hoy
86. *(2026-11-17)* haz lo del pr o lo de llevar los cambios a firebase crud con comandos pasamelos para ponerlo porfa y ya dejio a otro que pruebe lo que alte
87. *(2026-11-17)* [salida de terminal omitida]
88. *(2026-11-17)* pero al versiion que esta subida funciona y tiodo no? listo para presentarse
89. *(2026-11-17)* okey entonces para probar el flujo en la demo ocmo seria dame los pasos que debo probar
90. *(2026-11-17)* okey y para el lab para conectarlo al firebase o a la otra pc o para editarlo como serria

## Revisión y cierre

91. *(2026-12-14)* al parecer ya han avanzado bastante todo el avanace esta en firebase--crud la rama esa o eso parece veriofica tdonde esta todo ya esta creo que casi todo terminado pero mi flujo esta fallando que no funcinoa bien con lo de rtaxista asi que revisa todo por favor y si te falta alog mas de contexto me avisas o para preguntar que necesitas para terminar porque ya debemos terminar el proyecto por ocmpleto
92. *(2026-12-14)* no creo que el problema sea taxista, el flujo falla en cliente, o sea en la parte de cliente cuando solicita un taxista, o ahi verifica bien que faltaria
93. *(2026-12-14)* termina de verificar todo el flujo que queda y lo que falta para que el proyecto este 100% que no haya bugs que se respeten todos los epacios imagenes todo, y prueba lo del taxista desdde cliente a ver si ya funcina
94. *(2026-12-14)* dejalo en 0 por defecto, muestralo lo que dices, yt lo tercero tambien, y ya, despeus muestrame todo l oqeu a avanzasrte lo que falta para dejarselo a m i compañero
95. *(2026-12-14)* ahora hay archbuivos que no se peuiden subir al repo como local properties y json google, normal si los habilito y que puedan subirse y verse? no se me bajan el repo? porque es molesto pasarlo por winrar o gmail o asi, respondeme rapido
96. *(2026-12-14)* sacale captura de pantalla a los homes o pantalla de inicio de los usuarios, superadmin, admin taxista, ya tengo el de cliente, y pasalo, rapido
97. *(2026-12-14)* pasame los prompts que usaste para el proyecto todo en si para pasarlo o subel oa algun lado den github, si l oactualizaste? para lo de reporte de uso de ia que mencionaron

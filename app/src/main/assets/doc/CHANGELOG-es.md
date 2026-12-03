******

### Historial De Versiones

******

# v1.3.0

###### 2026/12/03

* `Aviso` Runtime Kit (AutoJs6 6.8.1 / 6642): Las aplicaciones empaquetadas con esta versión ya no incluyen las funciones que solo usa AutoJs6; los módulos que requieren plugins, como camera, gallery y terminal, no están disponibles en las aplicaciones empaquetadas, y al llamarlos se produce el error PACKAGED_APP_UNAVAILABLE
* `Función` Las aplicaciones empaquetadas pueden conservar solo algunos idiomas: la opción de idiomas conservados de la página de compilación (campo locales de la configuración del proyecto) elimina los textos de interfaz y los archivos de los demás idiomas, la lista de idiomas de la aplicación del sistema muestra solo los conservados y el APK ocupa menos; los recursos predeterminados y el inglés se conservan siempre, y sin configuración se conservan todos los idiomas
* `Función` Las aplicaciones empaquetadas pueden omitir el servicio de accesibilidad o el servicio de escucha de notificaciones: las opciones correspondientes de la página de compilación (campos accessibilityService / notificationListenerService de la configuración del proyecto) eliminan esas declaraciones, y la aplicación deja de aparecer en la lista de servicios de accesibilidad o de acceso a notificaciones del sistema; sin configuración ambos se declaran
* `Función` Las aplicaciones empaquetadas pueden incluir la compilación DEX en tiempo de ejecución: al marcar la opción Compilación DEX en tiempo de ejecución de la página de compilación (Runtime DEX Compilation en el campo libs de la configuración del proyecto) se añade el compilador R8 (D8) incluido en el Runtime Kit, y la aplicación puede convertir a dex y cargar en tiempo de ejecución jar de archivos class (por ejemplo runtime.loadJar); sin ella no lleva compilador y el APK ocupa unos 6 MiB menos (requiere una compilación emparejada con AutoJs6 6.8.1 o posterior)
* `Corrección` Runtime Kit (AutoJs6 6.8.1 / 6642): Las aplicaciones empaquetadas con "El inicio requiere acceso al almacenamiento compartido" activado (requiresSharedStorage en launchConfig de project.json) se cerraban en cuanto aparecía el diálogo de acceso al almacenamiento, si aún no tenían el acceso y mostraban la pantalla de inicio al iniciar; en Android 10 y versiones anteriores, el diálogo ya no menciona "El acceso a todos los archivos", que esas versiones no tienen; las aplicaciones ya empaquetadas deben empaquetarse de nuevo con esta versión
* `Corrección` Runtime Kit (AutoJs6 6.8.1 / 6642): Cuando el project.json de una aplicación empaquetada no incluía los permisos necesarios para el servicio de primer plano, la captura de pantalla o el inicio al arrancar, activar "Servicio de primer plano" provocaba un cierre inesperado, la captura de pantalla solo fallaba después de aceptar la autorización, o la aplicación no se ejecutaba al arrancar sin ningún aviso; ahora estos permisos se conservan siempre al empaquetar y, si faltan, se indica directamente el motivo; las aplicaciones ya empaquetadas deben empaquetarse de nuevo con esta versión
* `Corrección` Runtime Kit (AutoJs6 6.8.1 / 6642): Las aplicaciones empaquetadas no veían otras aplicaciones en Android 11 y posteriores, app.launch / launchApp devolvían false para aplicaciones instaladas, y app.launchApp no iniciaba la que tiene punto de entrada de inicio cuando varias aplicaciones compartían el mismo nombre; las aplicaciones ya empaquetadas deben empaquetarse de nuevo con esta versión
* `Corrección` Runtime Kit (AutoJs6 6.8.1 / 6642): En las aplicaciones empaquetadas, el aviso de servicio de accesibilidad desactivado pedía elegir AutoJs6 en lugar de la propia aplicación empaquetada, y no se leía useFeatures, por lo que no se podía usar continuation; las aplicaciones ya empaquetadas deben empaquetarse de nuevo con esta versión
* `Corrección` Al cancelar una compilación durante el paso de firma, el registro mostraba un error ClosedByInterruptException y la compilación se notificaba como fallida en lugar de cancelada; ahora cancelar detiene la firma de inmediato, elimina la salida sin terminar y notifica la compilación como cancelada, y la aplicación puede volver a compilarse enseguida
* `Mejora` Runtime Kit (AutoJs6 6.8.1 / 6642): Las aplicaciones empaquetadas ya no incluyen el código, los recursos ni los textos de interfaz que solo usa AutoJs6 (inicio, configuración, editor, centro de plugins, etc.), por lo que el APK ocupa unos 5 MiB menos, y los textos de cada idioma de la interfaz ocupan también aproximadamente la mitad que antes
* `Mejora` Runtime Kit (AutoJs6 6.8.1 / 6642): Las aplicaciones empaquetadas tampoco incluyen ya los paquetes complementarios, el gestor de archivos, el centro de plugins, el código de empaquetado y compilación ni las bibliotecas relacionadas que solo usa AutoJs6, ni el código cliente de los plugins Python, Lua, QuickJS, AutoJs4, Java y Kotlin Runtime, por lo que el APK ocupa unos 5,6 MiB menos, y los textos de cada idioma de la interfaz, aproximadamente un tercio menos; junto con la entrada anterior y sin el compilador DEX, el APK ocupa en total unos 16,5 MiB menos; cuando un script usa estas funciones o bibliotecas, el error explica que solo están disponibles en AutoJs6
* `Mejora` Runtime Kit (AutoJs6 6.8.1 / 6642): Cuando una aplicación empaquetada abre otra aplicación desde segundo plano con app.launch u otros métodos similares, la advertencia indica cada permiso que falta ("mostrar sobre otras aplicaciones", y "Mostrar ventanas emergentes mientras se ejecuta en segundo plano" en MIUI / HyperOS) y dónde concederlo en los ajustes del sistema; a una aplicación empaquetada que no declara SYSTEM_ALERT_WINDOW se le indica marcarlo en la página de compilación y volver a compilar
* `Mejora` Al compilar con éxito, los idiomas conservados que se ignoraron (idiomas que la plantilla no ofrece) y la falta del complemento de compilación DEX en tiempo de ejecución se comunican a AutoJs6 por separado, que los indica en el diálogo de compilación correcta en el idioma actual de la interfaz (requiere AutoJs6 6.8.1 o posterior)
* `Mejora` Durante los pasos largos como la firma, el tiempo transcurrido en el paso y el tamaño ya escrito se comunican a AutoJs6 cada 5 segundos, que así muestra el avance de forma continua y no muestra el aviso de falta de avance mientras el paso transcurre con normalidad (requiere AutoJs6 6.8.1 o posterior)
* `Mejora` Se reescribieron las instrucciones del Centro de plugins en cuatro partes: primeros pasos, funciones principales, requisitos y preguntas frecuentes
* `Mejora` Se reemplazaron los enlaces a autojs6.com por sus direcciones en GitHub (el dominio caduca en marzo de 2027)

# v1.2.27

###### 2026/11/03

* `Corrección` Cada paquete del plugin específico de una ABI declaraba universal en la meta-data de manifiesto SUPPORTED_ABIS; ahora declara las ABI compatibles con su Runtime Kit integrado

# v1.2.26

###### 2026/10/22

* `Función` Runtime Kit (AutoJs6 6.8.0 / 5850): Control de tareas ai.agent, eventos y contexto/resultados de scripts registrados para Node.js, Bun y Workers, con autorización explícita para las aplicaciones empaquetadas

# v1.2.25

###### 2026/10/22

* `Función` Generación de texto con IA, transmisión, catálogo de modelos y sesiones persistentes para Node.js, Bun y Workers, con cancelación y consentimiento por aplicación en 3-Stone AI

# v1.2.24

###### 2026/10/21

* `Mejora` Runtime Kit: Flow within/scope para Node.js, Bun y Workers, con raíces de búsqueda heredadas, navegación por brújula, proyecciones tipadas y sobrecargas press/swipe/gesture/gestures

# v1.2.23

###### 2026/10/21

* `Mejora` Runtime Kit: Clics avanzados, desplazamiento, entrada, recopilación de listas y espera de eventos reales de Flow para Node.js, Bun y Workers, con suscripciones listas, validación de instantáneas y cancelación

# v1.2.22

###### 2026/10/21

* `Mejora` Runtime Kit: Cadenas asíncronas flow y esperas de condición/estabilidad para Node.js, Bun y Workers, con cancelación de ramas, reintentos por paso e instantáneas de la interfaz del anfitrión

# v1.2.21

###### 2026/10/21

* `Mejora` Runtime de aplicaciones generadas: Conexiones de correo, mensajes, adjuntos y vigilancia de buzones, con cancelación y limpieza de Workers

# v1.2.20

###### 2026/10/21

* `Mejora` Runtime Kit - Node.js/Bun/Worker: Lectura de EPUB, exportación de recursos, búsqueda y sesiones del lector con eventos

# v1.2.19

###### 2026/10/20

* `Función` API speech de reconocimiento y gestión de modelos para Node.js, Bun y Workers con WAV/PCM, dictado y activación por voz, instalación/importación, síntesis y cancelación

# v1.2.18

###### 2026/10/20

* `Función` API de síntesis de voz para Node.js, Bun y Workers con consultas de motores y voces, lectura, silencio, archivos de audio y eventos de tareas

# v1.2.17

###### 2026/10/20

* `Función` Callbacks Java, subclases generadas y carga de JAR/DEX para Node.js, Bun y Workers, con resultados Promise, llamadas a la superclase y limpieza al terminar
* `Corrección` Cierre prematuro de la actividad de inicio en aplicaciones Bun con páginas ocultas, que permite al sistema finalizar el proceso durante el arranque en frío

# v1.2.16

###### 2026/10/20

* `Función` Interoperabilidad Java/Android para Node.js, Bun y Workers, con constructores y miembros públicos, matrices, valores long exactos, sobrecargas explícitas y referencias Context

# v1.2.15

###### 2026/10/19

* `Función` Objetos Android para Node.js, Bun y Workers, con Paint, ColorStateList, colores del tema y URI FileProvider
* `Función` API persistentes de calendario e IntentTask para Node.js y Bun, con tareas diarias, semanales, mensuales, anuales, únicas, de cuenta atrás y de difusión
* `Corrección` URI FileProvider de aplicaciones generadas que usaban la autoridad de la plantilla en lugar de la del manifiesto real

# v1.2.14

###### 2026/10/19

* `Función` Control del dispositivo y diálogos para Bun y Workers de Node.js, con brillo, volumen y limpieza independiente de ventanas

# v1.2.13

###### 2026/10/19

* `Función` Eventos y notificaciones del anfitrión para Bun y Workers de Node.js, con limpieza independiente de suscripciones y notificaciones

# v1.2.12

###### 2026/10/19

* `Función` Shell del anfitrión con flujos, autorización Shizuku y limpieza de procesos para Bun, Node.js y Workers

# v1.2.11

###### 2026/10/19

* `Función` Muestras y suscripciones de sensores para Bun y Workers de Node.js, con cancelación y liberación automática de escuchas

# v1.2.10

###### 2026/10/19

* `Función` API database/sqlite del anfitrión para Bun y Workers de Node.js, con consultas parametrizadas, transacciones y persistencia

# v1.2.9

###### 2026/10/19

* `Función` API de archivos y almacenamiento persistente de Bun, con permisos independientes y almacenamiento compartido con Node.js

# v1.2.8

###### 2026/10/19

* `Función` API de accesibilidad, aplicaciones y portapapeles de Bun alineadas con Node.js, con permisos independientes y aplicaciones empaquetadas

# v1.2.7

###### 2026/10/18

* `Función` Adaptador para compartir pantalla WebView, captura de audio mediante servicio en primer plano y grabacion de camara nativa en segundo plano para Node.js/Bun y Node Worker

# v1.2.6

###### 2026/10/18

* `Función` Audio y video en directo con WebView getUserMedia/MediaRecorder, espera de Promise de pagina, solicitudes explicitas de permisos multimedia Android y ciclo de vida de Worker
* `Corrección` Las aplicaciones generadas conservan MODIFY_AUDIO_SETTINGS junto a RECORD_AUDIO para capturar audio en WebView

# v1.2.5

###### 2026/10/18

* `Función` Node.js/Bun: Captura de vídeo WebView y audio AAC/M4A en primer plano, con opciones multimedia, plazos configurables y limpieza de archivos temporales

# v1.2.4

###### 2026/10/18

* `Función` Node.js/Bun: Captura WebView de fotos completas, selección de archivos y directorios, lectura de bytes y descargas blob/data hacia los destinos elegidos

# v1.2.3

###### 2026/10/18

* `Función` Node.js/Bun: Descargas HTTP(S) de WebView, selección de archivos del sistema y callbacks asíncronos WebViewClient/WebChromeClient con reglas nativas de navegación y recursos

# v1.2.2

###### 2026/10/18

* `Función` Node.js/Bun: Carga WebView y resultados JavaScript, paneles Drawer, navegación y menús Toolbar, páginas ViewPager y eventos nativos asíncronos

# v1.2.1

###### 2026/10/18

* `Función` Node.js/Bun admiten formularios y diseños XML comunes, propiedades View asíncronas, asignaciones ordenadas, recuperación de errores y Workers

# v1.2.0

###### 2026/10/18

* `Función` APK Builder admite proyectos Bun firmados de forma independiente, con capacidades del host explícitas y un Runtime Kit compatible con Compose

# v1.1.0

###### 2026/10/11

* `Función` Los proyectos y scripts Node.js se empaquetan como aplicaciones con firma independiente, usan el plugin externo Node.js Runtime y muestran instrucciones de instalación cuando no está disponible

# v1.0.4

###### 2026/10/05

* `Mejora` Los iconos del centro de plugins usan los tamaños, posiciones, imágenes claras y oscuras y fondos circulares ajustados en Icon Studio, conservando fuentes y parámetros reproducibles
* `Mejora` Los iconos de información de la aplicación de Android comparten las imágenes y los fondos claros y oscuros de Icon Studio, conservando las imágenes transparentes del centro de plugins y las opciones del lanzador

# v1.0.3

###### 2026/09/20

* `Corrección` resources.arsc se almacena sin comprimir y alineado a 4 bytes en los APK generados para que las aplicaciones dirigidas a Android 11 o superior puedan instalarse
* `Corrección` Advertencias de lectura de SDK XML v4 con AGP 9.1 y comprobaciones de alineación nativa de APK activadas por error al ensamblar pruebas unitarias JVM, mediante los plugins de compilación compartidos 1.8.3
* `Mejora` Se eliminó el interruptor de compilación `enableRemoteBuild`; el plugin siempre declara su capacidad de compilación de APK
* `Mejora` compileSdk y targetSdk suben a 37 (Android 17); el comportamiento del plugin no depende del nuevo objetivo
* `Mejora` Reconstruir las cinco variantes ABI del Runtime Kit para AutoJs6 6.8.0 compilación 5282 con un rango explícito de compatibilidad del host

# v1.0.2

###### 2026/09/13

* `Corrección` Mantener la fecha de versión del complemento en inglés sin depender del idioma del equipo de compilación
* `Mejora` Recursos traducidos coherentes, activación explícita del complemento y validación de los paquetes de publicación

# v1.0.1

###### 2026/09/13

* `Mejora` Recursos traducidos coherentes, activación explícita del complemento y validación de los paquetes de publicación

# v6.8.0

###### 2026/09/11

* `Mejora` Verificación de compilación de la alineación de páginas de 16 KB en bibliotecas nativas de 64 bits, con controles del contrato manifest e informes JSON

# v1.0.0

###### 2026/09/10

* `Aviso` La ruta normal de Empaquetar aplicación ahora requiere el plugin APK Builder en el dispositivo; el interruptor heredado supportsRemoteBuild sigue desactivado pero ya no desactiva el empaquetado normal
* `Aviso` Primera versión formal de la línea independiente del plugin, emparejada exactamente con el Runtime Kit de AutoJs6 v6.8.0 (versionCode 5277); la versión compuesta del plugin es 1.0.0+autojs6-6.8.0 (versionCode 527701), el Centro de plugins selecciona la compilación ABI correspondiente mediante compat-matrix.json y las compilaciones remotas siguen desactivadas de forma predeterminada
* `Función` Se promovió el motor del plugin a única ruta formal de empaquetado en el dispositivo; AutoJs6 permanece ligero y valida independientemente cada APK devuelto
* `Función` La creación y verificación BKS/JKS pasó al plugin mediante una API de keystore versionada y de fallo seguro
* `Función` Introducidos SemVer 1.0.0 para el plugin, numeración de compilación independiente, nombres de versión compuestos y valores Android versionCode monotónicos que permiten varias versiones del plugin para el mismo host
* `Función` Añadidas variantes universal, arm64-v8a, armeabi-v7a, x86_64 y x86 con selección ABI exacta y respaldo universal
* `Función` Añadidos un contrato de intervalo de compatibilidad del host con cierre seguro y una matriz de compatibilidad autoritativa para que un intervalo de parches adyacentes validado explícitamente pueda compartir una compilación del plugin
* `Corrección` Se alineó la numeración de compilaciones remotas experimentales de un solo archivo con el compilador heredado y se añadió una comprobación previa y cerrada ante fallos del espacio de trabajo, basada en tamaños expandidos verificados, un límite de expansión de plantilla validado al compilar y una reserva de 256 MiB
* `Corrección` Se rechazan los metadatos y las directivas de código heredados para empaquetar Node.js integrado antes de BUILD/SIGN, con orientación para migrar al complemento Runtime externo, y se elimina la inyección obsoleta del servicio Manifest y los permisos de primer plano
* `Corrección` Se corrigió una carrera entre el cierre y el hilo de compilación en las sesiones remotas experimentales que podía volver a crear un espacio de trabajo eliminado tras cancelar o cerrar; la limpieza ahora espera al worker y no deja archivos residuales
* `Corrección` Reforzadas las compilaciones remotas experimentales: se rechaza el contenido cifrado temporal de TypeScript no declarado en el inventario de rutas y se detectan correctamente los almacenes de claves BKS personalizados tras normalizar el nombre de archivo en el espacio de trabajo
* `Corrección` Se restringieron los límites de entrada de la compilación remota experimental con validación estricta de tipos, tamaños y anidación de Parcelable/Bundle y project.json, límites para almacenes de claves, iconos y rutas ZIP, y correcciones de desbordamiento en el paquete ARSC y los nombres de salida derivados
* `Corrección` El complemento no se podía activar desde el centro de complementos después de instalarlo en algunos sistemas
* `Mejora` Ampliar la comprobación de archivos de proyecto y compilación a 262144 entradas, 4 GiB comprimidos, 2 GiB por entrada, 8 GiB extraídos en total y una relación de compresión de 2000:1
* `Mejora` El flujo de publicación de confianza admite ahora un modo de candidato aislado que genera cinco APK con firma de producción y evidence desde un artefacto Actions del host fijado, sin crear una Release ni actualizar la matriz de compatibilidad autoritativa
* `Mejora` Unificadas las reglas de validación de Runtime Kit entre Gradle y Python, incluidos resúmenes, tamaños, archivos obligatorios, entradas APK y coherencia de las cinco variantes
* `Mejora` Publicación junto a los cinco APK de un manifiesto de evidencias JSON legible por máquina que vincula hashes de artefactos, certificado de firma, versiones del plugin/host, intervalo de compatibilidad, ID de Runtime Kit y versiones de protocolo
* `Mejora` Actualizadas las instrucciones de instalación, las preguntas frecuentes, el ensayo de publicación y la documentación en 10 idiomas para versiones compatibles, selección ABI, recuperación tras una degradación y versionado independiente
* `Mejora` Unificar el diseño del README y la gestión de versiones de la plataforma Gradle

# v6.8.0 Alpha5

###### 2026/07/16

* `Aviso` Se empareja con AutoJs6 v6.8.0 Alpha5; las versiones compatibles del Centro de plugins resuelven automáticamente la compilación emparejada, mientras que una instalación manual usa la etiqueta Release o el sufijo autojs6- correspondiente; el plugin no tiene icono ni interfaz y se invoca automáticamente al empaquetar aplicaciones
* `Función` Permitido que AutoJs6 descubra el plugin y lea automáticamente su plantilla integrada, de modo que "Empaquetar aplicación" ya no depende de un APK de plantilla incluido en la aplicación principal
* `Función` Incluido el Runtime Kit completo: APK de plantilla, almacén de claves predeterminado, metadatos de ejecución y archivos de contrato
* `Función` Añadidas comprobaciones automáticas de compatibilidad de versión y protocolo antes de empaquetar, con advertencia o bloqueo ante discrepancias para evitar aplicaciones defectuosas
* `Función` Validados los resúmenes SHA-256 del Runtime Kit y las entradas requeridas de la plantilla al construir el plugin, e informado el resumen de la plantilla a AutoJs6 para re-verificación en ejecución
* `Función` Añadido un protocolo experimental de compilación remota que realiza una compilación ligera dentro del proceso del plugin (desactivado por defecto, debe activarse explícitamente al compilar)
* `Función` Conectado el flujo de publicación automatizado: cuando el repositorio principal de AutoJs6 publica una versión, se construye un APK de plugin emparejado, se firma con la clave de confianza, se verifica la huella del certificado y se publica
* `Función` Cubiertos 10 idiomas en los metadatos del plugin, las instrucciones, el README y el CHANGELOG: chino simplificado, chino tradicional (Hong Kong/Taiwán), inglés, francés, español, japonés, coreano, ruso y árabe

# v6.7.1 Alpha4

###### 2026/07/09

* `Aviso` Primera versión pública; se empareja con AutoJs6 de la misma versión (v6.7.1 Alpha4)
* `Función` Separado del repositorio principal de AutoJs6 como repositorio de plugin independiente, con la implementación inicial del servicio de plugin de APK de plantilla
* `Función` Establecida la canalización basada en el Runtime Kit, activada por el repositorio principal de AutoJs6, que obtiene, verifica, construye y publica el plugin

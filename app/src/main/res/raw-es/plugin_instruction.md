APK Builder Template proporciona la plantilla de aplicación independiente y el núcleo de empaquetado de "Construir APK" en AutoJs6, que empaqueta un script o un proyecto en un APK que funciona sin AutoJs6 instalado. El plugin no tiene icono ni interfaz; AutoJs6 lo llama automáticamente al empaquetar, todo ocurre en el dispositivo y no se sube el código fuente del proyecto.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. En el gestor de archivos de AutoJs6, abra el menú de un script o proyecto y elija "Construir APK"; el menú del editor tiene la misma opción.
3. Rellene la información de la aplicación e inicie el empaquetado; AutoJs6 llama automáticamente a este plugin para generar el APK.

### Funciones principales

- **Emparejamiento de versiones**: cada compilación del plugin corresponde a una versión de AutoJs6, indicada por el sufijo al final del nombre de versión (por ejemplo `+autojs6-6.8.0`); el Centro de plugins elige la compilación para el AutoJs6 actual y la arquitectura del dispositivo.
- **Firma**: incluye un almacén de claves predeterminado, y se puede usar uno personalizado al empaquetar.
- **Empaquetado en el dispositivo**: el empaquetado se hace en el mismo dispositivo; AutoJs6 revisa el APK generado por el plugin antes de guardarlo y conserva la salida anterior si el empaquetado falla.
- **Opciones de reducción**: con AutoJs6 6.8.1 o posterior, la página de compilación permite conservar solo algunos idiomas, omitir el servicio de accesibilidad o el servicio de escucha de notificaciones e incluir la compilación DEX en tiempo de ejecución cuando haga falta (necesaria cuando la aplicación empaquetada convierte a dex jar de archivos class en tiempo de ejecución; los jar del proyecto se convierten al empaquetar y se cargan sin ella).

### Requisitos

- Android 7.0 o posterior, AutoJs6 6.8.0 o posterior.
- La versión de AutoJs6 debe corresponder a la compilación del plugin: dentro del intervalo compatible sin coincidencia exacta se muestra un aviso de riesgo; fuera del intervalo no se puede empaquetar.

### Preguntas frecuentes

**Casos en que aparece "La plantilla APK Builder no está disponible"**

El aviso aparece cuando este plugin no está instalado, está desactivado o no corresponde al AutoJs6 actual. Toque "Centro de plugins" en el cuadro de diálogo, instale o active la compilación correspondiente al AutoJs6 actual y vuelva a intentarlo.

**Motivos de un aviso de versión antes de empaquetar**

La compilación del plugin es para otra versión de AutoJs6, pero la actual está dentro de su intervalo compatible declarado. Toque "Continuar con la plantilla del complemento" para seguir empaquetando, aunque la aplicación generada puede no funcionar bien; tras actualizar a la compilación correspondiente en el Centro de plugins, el aviso deja de aparecer.

**Motivos por los que el Centro de plugins pide desinstalar antes de instalar**

Cuando la compilación que corresponde al AutoJs6 actual tiene una versión inferior a la instalada (por ejemplo tras volver a una versión anterior de AutoJs6), Android no permite instalar una versión inferior encima; desinstale primero este plugin y después instálelo.

**Motivos por los que no hay icono en el escritorio**

El plugin no tiene una entrada propia y AutoJs6 solo lo llama al empaquetar. Su instalación se puede comprobar en la lista de aplicaciones de los ajustes del sistema.

Consulte [Documentación de AutoJs6 > Configuración del proyecto](https://supermonster003.github.io/AutoJs6-Documentation/#/projectConfig) para los ajustes de empaquetado de un proyecto, y la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template) para más información.

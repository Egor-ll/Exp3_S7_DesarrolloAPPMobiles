# VeterinariaApp

Proyecto Android Studio para la actividad sumativa de la semana 6.

## Módulos
- `:app`: actividad principal y punto de entrada.
- `:ui`: pantallas Jetpack Compose y `VeterinariaViewModel` con LiveData.
- `:data`: modelos `Cliente`, `Producto`, `Pedido`, `Mascota`, `Consulta`, cálculo de costos y repositorio.
- `:utils`: validaciones y formato de moneda.

## Navegación
La pantalla **Inicio** muestra el resumen de la clínica. Las secciones **Dueños**, **Mascotas**, **Pedidos** y **Consultas** tienen vistas independientes con sus respectivas listas y formularios para agregar registros. Los cambios actualizan el resumen y las listas mediante LiveData.

Las tarjetas de resumen de Inicio también son accesos directos: al tocarlas se abre la lista de Clientes, Pedidos, Mascotas o Consultas correspondiente.

La opción **Generar informe** del menú solicita al repositorio de Datos las consultas y sus relaciones con mascotas y dueños. Cada fila muestra el nombre de la mascota, su dueño y el motivo de consulta. El ViewModel publica el estado de carga y la pantalla presenta el indicador “Generando informe...” hasta recibir el resultado.

Los formularios rechazan valores vacíos, nombres con partes de una sola letra, caracteres no permitidos y textos demasiado cortos o largos. La información de demostración vive en memoria y se restablece al reiniciar la app.

## Actividad sumativa de la semana 6
- La pantalla principal y las secciones usan `AnimatedVisibility` con transiciones Fade In/Out al iniciar y navegar.
- El menú desplegable de la barra superior permite abrir Inicio, Dueños y clientes, Mascotas, Productos y pedidos, y Consultas.
- El `CircularProgressIndicator` informa la carga inicial y las operaciones de registro con mensajes contextuales.
- Al completar un registro, aparece un aviso breve de confirmación en pantalla.
- El repositorio de demostración trabaja en memoria. Las operaciones de registro y generación del informe se ejecutan de forma asíncrona y muestran mensajes de progreso contextuales; se conserva una pausa breve de demostración para que el indicador se alcance a observar.

## Validación y evidencias
El proyecto se compiló con Gradle y se validó en dos perfiles AVD con API 37: `Medium_Phone_API_37.0` (teléfono) y `VetCare_Tablet_API_37` (tableta). En ambos se comprobó navegación, menú, registro de pedidos y generación del informe; las capturas incluyen los estados de carga, confirmación y resultado. Las capturas nuevas se describen en `capturas/LEEME_evidencias.md`. El documento `Evidencias_VetCare_Semana6.docx` reúne y describe 27 capturas y se incluye en el ZIP de entrega junto al APK y el código fuente.

Para repetir la validación, abre el proyecto en Android Studio, sincroniza Gradle y ejecuta `app` en un AVD o dispositivo Android.

El APK de demostración compilado está incluido en `APK/VetCare-debug.apk` dentro del paquete de entrega.

## Ejecutar
Abre esta carpeta en Android Studio, usa JDK 21 para Gradle y sincroniza el proyecto. Requiere Android SDK 36. La app se compiló y se ejecutó en perfiles AVD de teléfono y tableta con API 37.

Las capturas están en `capturas/`. Para la evidencia de la estructura modular, revisa `capturas/estructura_modular.txt` y toma una captura del panel Project de Android Studio si tu docente exige la captura literal del IDE.

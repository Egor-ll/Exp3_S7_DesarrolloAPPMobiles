# VeterinariaApp — Experiencia 3, Semana 7

Aplicación Android para gestionar información básica de una clínica veterinaria. Esta versión organiza el proyecto con una arquitectura por módulos y el patrón MVVM para separar la interfaz, el estado de presentación, las operaciones de datos y los modelos del dominio.

## Funcionalidades

- Inicio con resumen de clientes, mascotas, pedidos y consultas.
- Listados y registro de dueños, mascotas, pedidos y consultas.
- Catálogo de productos de ejemplo.
- Informe de consultas relacionado con la mascota y su dueño.
- Validación de datos y mensajes de estado en los formularios.
- Interfaz construida con Jetpack Compose y Material 3.

Los datos se guardan en memoria mediante un repositorio de demostración. Se reinician al cerrar o reiniciar el proceso de la aplicación; esta entrega no incorpora persistencia en base de datos.

## Arquitectura

El proyecto se divide en los siguientes módulos Gradle:

| Módulo | Responsabilidad |
| --- | --- |
| `:app` | Punto de entrada Android y composición de dependencias. Crea el repositorio y la fábrica de ViewModels. |
| `:ui` | Pantallas Compose, estado de presentación y ViewModels. |
| `:domain` | Modelos del negocio y contrato `VeterinariaRepository`. |
| `:data` | Implementación en memoria del repositorio y datos de ejemplo. |
| `:utils` | Validaciones y utilidades compartidas, como formato de moneda. |

### Flujo de dependencias y datos

`app` conecta la implementación del repositorio (`data`) con los ViewModels de `ui`, que dependen del contrato y los modelos de `domain`. La interfaz Compose observa el estado expuesto por los ViewModels y les envía acciones del usuario.

ViewModels principales:

- `MainViewModel`: carga y expone los datos generales que alimentan el resumen y las listas.
- `RegistroViewModel`: valida y coordina el registro de dueños, mascotas, pedidos y consultas.
- `ConsultaViewModel`: carga el catálogo y prepara los datos del informe de consultas.

La validación reutilizable y el formato de moneda están en `utils`. La interfaz todavía contiene algunas búsquedas para relacionar registros al mostrarlos; esa responsabilidad se puede trasladar al dominio/repositorio en una iteración posterior para dejar las pantallas más simples.

## Requisitos y configuración

- Android Studio con soporte para Android Gradle Plugin 8.13.2.
- Gradle Wrapper 8.13 (incluido en el proyecto).
- JDK 17 o compatible con la configuración de Gradle.
- Android SDK 36.
- Emulador Android o dispositivo con Android 7.0 (API 24) o superior.

Abre la carpeta raíz `VeterinariaApp` en Android Studio, espera la sincronización de Gradle y ejecuta la configuración `app` en un emulador o dispositivo conectado.

Para compilar desde PowerShell en Windows:

```powershell
.\gradlew.bat assembleDebug
```

El APK generado queda en:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Validación realizada

- La compilación `assembleDebug` finalizó correctamente después de la reestructuración.
- Se revisaron manualmente Inicio, el listado y formulario de dueños, y el informe en el emulador de teléfono.
- Se creó el AVD `Tablet_10_API_37` (10 pulgadas, Android 37, 2560 × 1600), se instaló VetCare y se revisaron Inicio, Consultas e Informe.
- Las pruebas realizadas fueron manuales; el proyecto no incorpora una suite de pruebas automatizadas.

## Evidencias y entrega

- Las capturas de teléfono y tablet están en `Capturas/`.
- El informe de cambios y evidencias está en `Informe_VetCare_Semana7_MVVM.docx`.
- El APK actualizado está en `APK/VetCare-debug.apk`. También se puede regenerar con `.\gradlew.bat assembleDebug`; Gradle lo deja en `app\build\outputs\apk\debug\app-debug.apk`.
- Para completar el formato de entrega solicitado por la pauta, falta comprimir la carpeta del proyecto en ZIP o RAR.
## Estructura resumida

```text
VeterinariaApp/
├── app/       # Aplicación Android y composición de dependencias
├── data/      # Repositorio en memoria
├── domain/    # Modelos y contrato del repositorio
├── ui/        # Pantallas Compose y ViewModels
└── utils/     # Validaciones y utilidades compartidas
```

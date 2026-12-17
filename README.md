# EcoRuta Chile

Aplicación Android desarrollada en **Kotlin** y **Jetpack Compose** para el registro y gestión de Puntos Limpios de reciclaje (Asignatura DSY1105).

## Funcionalidades principales
- **Arquitectura MVVM:** Separación en capas `data` (`local`, `remote`), `domain` (`model`) y `ui` (`screens`, `viewmodel`).
- **Validación en tiempo real:** Verifica que el nombre del punto limpio tenga al menos 4 caracteres, mostrando alertas animadas y habilitando el registro solo cuando es válido.
- **Cámara integrada (`FileProvider`):** Captura de foto de evidencia guardada de forma segura en la caché del dispositivo.
- **Geolocalización (GPS):** Solicitud de permisos en tiempo de ejecución y asociación de coordenadas al punto limpio.
- **Consumo de APIs (Retrofit):** Integración con **Open-Meteo** para consultar el clima actual y estructura preparada para microservicio local.
- **Pruebas unitarias:** Validación de la lógica del ViewModel mediante JUnit y MockK (`MainViewModelTest`).

## Tecnologías utilizadas
- Kotlin
- Jetpack Compose & Material 3
- ViewModel & StateFlow
- Retrofit2
- JUnit / MockK

## Cómo ejecutar el proyecto
1. Clonar este repositorio.
2. Abrir la carpeta del proyecto en **Android Studio**.
3. Sincronizar Gradle y ejecutar en un emulador o dispositivo Android.
4. Para instalar la versión compilada, utilizar el archivo `app-release.apk`.
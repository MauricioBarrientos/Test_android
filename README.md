# CountriesApp

Aplicacion Android en Kotlin con Jetpack Compose que consume la API publica de Rest Countries y permite gestionar paises favoritos con persistencia local.

## Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM + Clean Architecture
- Hilt
- Retrofit + OkHttp
- Room
- Coroutines + Flow
- Navigation Compose
- Coil + coil-svg

## Requisitos

- JDK 17 o superior
- Android SDK 35
- Android Studio reciente

## Ejecutar

1. Configura `JAVA_HOME` apuntando al JDK 17+.
2. Abre el proyecto en Android Studio.
3. Sincroniza Gradle.
4. Ejecuta:

```bash
./gradlew assembleDebug
```

## Estructura

- `data/`: remoto, local y repositorio
- `domain/`: modelos e interfaces
- `presentation/`: viewmodel, pantallas Compose y navegacion
- `di/`: modulo de inyeccion de dependencias

## Funcionalidades

- Listado de paises desde `https://restcountries.com/v3.1/all`
- Busqueda con debounce de 300ms desde `https://restcountries.com/v3.1/name/{name}`
- Favoritos persistentes en Room
- Tab de todos y tab de favoritos
- Detalle por pais con datos extendidos
- Manejo de errores con `Result<T>` y reintento

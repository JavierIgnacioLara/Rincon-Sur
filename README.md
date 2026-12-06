# Rincón Sur – Control de flujo de personas

Aplicación Android para registrar el flujo de personas que entran a la tienda por sus distintos accesos. Los datos se guardan en un backend propio y la app los consume con Retrofit.

Proyecto del ramo DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC.

**Integrantes:** Javier Lara y Javiera Rebolledo

## Tecnologías

- **App:** Kotlin, Jetpack Compose, Material 3, arquitectura MVVM
- **Conexión al backend:** Retrofit, Gson, OkHttp
- **Cámara:** CameraX
- **Backend:** Spring Boot, JPA, MySQL
- **Pruebas unitarias:** Kotest, MockK, kotlinx-coroutines-test

## Estructura de la app

```
app/src/main/java/com/example/proyectorinconsur/
├── data/        remote (ApiService, RetrofitClient), repository, session
├── model/       modelos de dominio
├── viewmodel/   ViewModels y estados de UI
└── ui/          pantallas, componentes, navegación y tema
```

## Cómo ejecutarlo

### Backend
1. Iniciar MySQL (Laragon) y crear la base `rinconsur_db`.
2. Abrir el proyecto del backend y revisar `application.properties` (usuario y clave de MySQL).
3. Ejecutar `./mvnw spring-boot:run`. El servidor queda en `http://localhost:8080/api/v1/`.

El backend se entrega en un archivo comprimido aparte.

### App
1. Abrir este proyecto en Android Studio y sincronizar Gradle.
2. Iniciar un emulador. La app usa `http://10.0.2.2:8080/api/v1/`, que es el `localhost` del computador.
3. Ejecutar la app.

Con un celular físico hay que cambiar `BASE_URL` en `RetrofitClient.kt` por la IP del computador.

## Usuarios de prueba

| Rol | Correo               | Clave  |
|---|----------------------|--------|
|admin| admin@rinconsur.cl   | 1234   |
| Administrador | admin@rinconsur.cl   | 1234   |
| Operador | javiera@rinconsur.cl | 123456 |

El primer usuario que se crea en un sistema vacío queda como administrador.

## Roles

- **Administrador:** crea, edita y elimina operadores, y edita o elimina registros del historial.
- **Operador:** abre y cierra su turno y registra personas por acceso.

## Endpoints (`/api/v1/`)

| Recurso | Métodos |
|---|---|
| `auth/login` | POST |
| `usuarios` | GET, POST, PUT, DELETE |
| `turnos` | GET, POST, PUT |
| `registros` | GET, POST, PUT, DELETE |

## Pruebas unitarias

Hay una prueba por integrante en `app/src/test/`:

- `LoginViewModelTest` (Javier)
- `TurnoRepositoryTest` (Javiera)

Se ejecutan con clic derecho sobre la clase > Run, o con `./gradlew testDebugUnitTest`.

## APK

`app-debug.apk`, firmado con `FirmaDeveloper.jks`. Ambos se entregan por separado.

## Limitaciones

- No usa JWT: el rol se controla solo desde la interfaz.
- La comunicación es por HTTP, solo para desarrollo.
# Rincón Sur – Control de flujo de personas

App Android (Kotlin, Jetpack Compose, Material 3, MVVM) para registrar el flujo
de personas por los accesos de una tienda. Los datos se guardan en un backend
propio (Spring Boot + MySQL) y la app los consume con Retrofit.

**Integrantes:** Javier Lara y Javiera Rebolledo (Duoc UC, DSY1105)

## Tecnologías
- App: Kotlin, Jetpack Compose, Material 3, MVVM, Retrofit 2.11, Gson, OkHttp
- Backend: Spring Boot, JPA, MySQL, BCrypt
- Pruebas: Kotest, MockK, coroutines-test

## Cómo ejecutar

### 1. Base de datos
1. Abrir Laragon e iniciar MySQL.
2. Crear la base `rinconsur_db` (si no existe).

### 2. Backend
1. Abrir la carpeta `backend/`.
2. Revisar `src/main/resources/application.properties` ([usuario] y [clave] de MySQL).
3. Ejecutar: `./mvnw spring-boot:run`
4. El servidor queda en `http://localhost:8080/api/v1/`.

### 3. App Android
1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Iniciar un emulador (la app usa `http://10.0.2.2:8080/api/v1/`, el localhost del PC).
3. Ejecutar la app (Run).
4. Con un celular físico, cambiar `BASE_URL` en `RetrofitClient.kt` por la IP del PC.

## Credenciales de prueba
| Rol | Correo | Clave |
|---|---|---|
| Administrador | [correo] | [clave] |
| Operador | [correo] | [clave] |

El primer usuario que se crea en un sistema vacío es administrador.

## Roles
- **Administrador:** gestiona operadores (crear, editar, eliminar) y edita o elimina registros del historial.
- **Operador:** abre y cierra turno y registra personas.

## Endpoints principales (`/api/v1/`)
`auth/login`, `usuarios`, `turnos`, `registros` (GET, POST, PUT, DELETE según el caso).
Colección de Postman incluida en `postman/`.

## Pruebas unitarias
`app/src/test/...`: `LoginViewModelTest` (Javier) y `TurnoRepositoryTest` (Javiera).
Ejecutar con clic derecho sobre la clase > Run, o `./gradlew testDebugUnitTest`.

## APK
`app-debug.apk` firmado con `FirmaDeveloper.jks` (entregados por separado).

## Limitaciones
Sin JWT: el rol se controla en la interfaz. HTTP solo para desarrollo.
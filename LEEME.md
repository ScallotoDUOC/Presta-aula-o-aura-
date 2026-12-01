# PrestaAula (reconstrucción del proyecto)

App Android (Kotlin, Jetpack Compose, Room) para reservar equipos del colegio.

Cómo abrirla:
1. Android Studio > Open > elige la carpeta PrestaAula.
2. Espera el Sync. Si Android Studio ofrece actualizar Gradle/AGP/Kotlin, acepta.
3. Run en un emulador o celular (minSdk 26).

Usuarios de demostración (se crean la primera vez que se abre la app):
- admin@marcelapaz.cl / Admin12345  (Jefe administrador)
- utp@marcelapaz.cl / Utp12345  (Jefe de UTP, solo lectura)
- cra@marcelapaz.cl / Cra12345  (Encargado CRA)
- docente@marcelapaz.cl / Docente123  y docente2@marcelapaz.cl / Docente123  (Docentes)

Archivos que se escribieron de nuevo porque no existían en la conversación
(revísalos si tenías una versión propia): Schedule.kt (bloques horarios, días y tipos de equipo),
PasswordHasher.kt, FormComponents.kt, MainActivity.kt, PrestaAulaApp.kt, recursos (res/) y los archivos Gradle.

## Pruebas unitarias
Están en `app/src/test/java`. Se ejecutan sin emulador:
- Android Studio: clic derecho sobre la carpeta `test` > Run Tests, o
- Terminal: `./gradlew testDebugUnitTest` (informe en `app/build/reports/tests/testDebugUnitTest/index.html`).

# CIM UC Móvil

## 1. Nombre del proyecto

**CIM UC Móvil (CIMUCM)**: aplicación móvil Android para explorar los proyectos de I+D, las capacidades y las oportunidades de colaboración del **Centro UC de Innovación en Madera**. Asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Evaluación Parcial 4).

- App móvil: Kotlin + Jetpack Compose + Material 3, arquitectura MVVM.
- Backend: 2 microservicios Spring Boot (Java 17) con base de datos H2.
- API externa: Crossref (publicaciones científicas), consumida con Retrofit.

## 2. Integrantes

| Integrante | Responsabilidades principales |
|---|---|
| Cristopher Meneses | Microservicios Spring Boot (`proyectos-service`, `contactos-service`), app Android (Retrofit, repositorios, ViewModels, pantallas, integración Crossref), pruebas unitarias, llave `.jks` y APK firmado |
| Joaquín Sandoval | Capturas de evidencia y revisión del README; video individual (Parcial 5) |
| Nicolás Vera | Pruebas del CRUD completo en el emulador con los microservicios y entrega del código fuente en el AVA; video individual (Parcial 5) |

## 3. Funcionalidades

- **Inicio**: banner del centro y carrusel de proyectos destacados (datos desde el microservicio).
- **Buscar y filtrar**: búsqueda por texto y filtro por línea de investigación (las líneas salen de los datos reales).
- **Proyectos (CRUD completo)**: crear (botón `+` en Buscar), ver detalle, **editar** y **eliminar** (con confirmación). Persisten en `proyectos-service`.
- **Detalle del proyecto**: información completa, compartir (Intent nativo), favorito animado y **publicaciones científicas relacionadas** (API externa Crossref).
- **Oportunidades**: convocatorias de tesis y pasantías, con acceso directo al formulario de contacto.
- **Contacto**: formulario con validaciones; la solicitud se **guarda en `contactos-service`** y luego abre la app de correo (Intent nativo).
- **Mis Solicitudes (CRUD)**: lista las solicitudes guardadas, permite **editar el mensaje** y **eliminarlas**.
- **Favoritos**: almacenamiento local con SharedPreferences (independiente de los microservicios).
- **Manejo de errores**: indicadores de carga, mensajes claros si no hay conexión y botón **Reintentar**.

## 4. Endpoints utilizados

### Microservicio `proyectos-service` (puerto 8081)

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/proyectos` | Lista todos los proyectos |
| GET | `/api/proyectos/{id}` | Obtiene un proyecto |
| POST | `/api/proyectos` | Crea un proyecto |
| PUT | `/api/proyectos/{id}` | Actualiza un proyecto |
| DELETE | `/api/proyectos/{id}` | Elimina un proyecto |

### Microservicio `contactos-service` (puerto 8082)

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/contactos` | Lista las solicitudes (más recientes primero) |
| GET | `/api/contactos/{id}` | Obtiene una solicitud |
| POST | `/api/contactos` | Crea una solicitud |
| PUT | `/api/contactos/{id}` | Actualiza una solicitud |
| DELETE | `/api/contactos/{id}` | Elimina una solicitud |

Ambos validan los datos (respuesta `400` con el detalle de cada campo inválido) y usan una base de datos H2 en archivo (consola en `/h2-console`).

### API externa: Crossref

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://api.crossref.org/works?query=...&rows=5&select=...` | Publicaciones relacionadas con la línea de investigación del proyecto (sección "Publicaciones relacionadas" del detalle) |

## 5. Pasos para ejecutar

### Requisitos
- Android Studio (con un emulador, API 34 o superior)
- JDK 17 y Maven (o un IDE con soporte Maven, como IntelliJ IDEA)

### 1) Levantar los microservicios
Desde la carpeta `evaluacion 3/cimucm-entrega/CIMUCM`, en dos terminales:

```bash
cd backend/proyectos-service
mvn spring-boot:run        # http://localhost:8081/api/proyectos

cd backend/contactos-service
mvn spring-boot:run        # http://localhost:8082/api/contactos
```

También se pueden ejecutar `ProyectosApplication` y `ContactosApplication` desde el IDE. `proyectos-service` carga 3 proyectos de ejemplo la primera vez.

### 2) Ejecutar la app
1. Abrir en Android Studio la carpeta `evaluacion 3/cimucm-entrega/CIMUCM` (la que contiene `settings.gradle.kts`) y esperar el sync de Gradle.
2. Con los microservicios encendidos, ejecutar la app en un **emulador** (accede al PC con `10.0.2.2`, ya configurado en `ConfigRed.kt`).
3. En un **celular físico**: conectarlo a la misma red Wi-Fi del PC y cambiar `HOST` en `app/src/main/java/com/example/cimucm/data/remote/ConfigRed.kt` por la IP local del PC (por ejemplo `http://192.168.1.50`).

### 3) Pruebas unitarias
En Android Studio: clic derecho sobre `app/src/test` → **Run Tests in 'test' with Coverage**.
Por consola: `./gradlew testDebugUnitTest`

Cubren los ViewModels, los repositorios (con MockK), los mapeos de datos, el manejo de errores y las validaciones (JUnit 4, MockK y kotlinx-coroutines-test).

## 6. Captura del APK firmado y .jks

### Cómo generar el APK firmado
1. Crear la llave (una sola vez), desde la carpeta `CIMUCM` (PowerShell, con el `keytool` incluido en Android Studio):
   ```powershell
   & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore keystore/cimucm-release.jks -alias cimucm -keyalg RSA -keysize 2048 -validity 10000 -storepass cimucm2026 -keypass cimucm2026 -dname "CN=Cristopher Meneses, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL"
   ```
   (o desde Android Studio: *Build → Generate Signed App Bundle / APK → APK → Create new...*, con ruta `keystore/cimucm-release.jks`, alias `cimucm` y clave `cimucm2026`).
2. La configuración de firma ya está en `app/build.gradle.kts` (`signingConfigs`).
3. Generar el APK en modo release (si la terminal no encuentra Java, usar el de Android Studio):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   .\gradlew assembleRelease
   Copy-Item app\build\outputs\apk\release\app-release.apk apk\CIMUCM-release.apk
   ```
   Resultado: `app/build/outputs/apk/release/app-release.apk`, copiado como `apk/CIMUCM-release.apk`.
4. Comprobar la firma del APK:
   ```powershell
   $a = Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" | Sort-Object Name | Select-Object -Last 1
   & "$($a.FullName)\apksigner.bat" verify --print-certs apk\CIMUCM-release.apk
   ```
   Debe mostrar `Signer #1 certificate DN: CN=Cristopher Meneses, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL`.

Las instrucciones para recrear la llave también están en `keystore/LEEME.txt`.

> La llave usa una contraseña de ejemplo y se incluye en el repositorio solo porque la pauta lo exige para esta evaluación. En un proyecto real nunca se sube un `.jks` ni sus claves.

### Evidencias
- **APK firmado**: `apk/CIMUCM-release.apk`
- **Llave generada**: `keystore/cimucm-release.jks`

Evidencia: verificación de la firma del APK con apksigner y listado de la llave con keytool.

![APK firmado](docs/img/apk-firmado.png)
![Llave .jks](docs/img/jks.png)

## Estructura del repositorio

```
app/                         App móvil (Kotlin + Jetpack Compose)
  data/remote/               Retrofit: APIs, DTOs y ConfigRed
  data/repository/           Repositorios (acceso a microservicios y API externa)
  viewmodel/                 ViewModels (MVVM)
  ui/                        Pantallas y componentes Compose
  src/test/                  Pruebas unitarias
backend/
  proyectos-service/         Microservicio Spring Boot (8081)
  contactos-service/         Microservicio Spring Boot (8082)
keystore/  apk/  docs/       Llave de firma, APK y evidencias
```

## Planificación y trabajo en equipo
Repositorio: https://github.com/cristopher35/DSY1105-009V_Cristopher_Meneses (carpeta `evaluacion 3`).

Tablero de Trello: https://trello.com/b/CO0x9XwT/cimucm-evaluacion-4 (el docente fue invitado al tablero). Ver `docs/TRELLO.md` para la organización de tareas.

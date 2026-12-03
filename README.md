# DSY1105 · Desarrollo de Aplicaciones Móviles

Repositorio de las evaluaciones del ramo **DSY1105 (sección 009V)** de Duoc UC.
Cada evaluación vive en su propia carpeta, con sus instrucciones para abrirla y ejecutarla.

**Autor del repositorio:** Cristopher Meneses
**Equipo de trabajo (Evaluaciones 2 y 3):** Cristopher Meneses · Joaquín Sandoval · Nicolás Vera

## Índice

| Carpeta | Contenido | Tecnologías | Documentación |
|---|---|---|---|
| [`Evaluacion1/Entrega 1`](Evaluacion1/Entrega%201) | Ejercicios de Kotlin de la primera evaluación | Kotlin, Gradle | Este archivo |
| [`evaluacion 2`](evaluacion%202) | App CIMUCM con datos simulados (sin servidor) | Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose | [README](evaluacion%202/README.md) |
| [`evaluacion 3`](evaluacion%203/cimucm-entrega/CIMUCM) | App CIMUCM conectada a una API externa y a microservicios propios | Kotlin, Compose, MVVM, Retrofit, Spring Boot, JUnit, MockK | [README](evaluacion%203/cimucm-entrega/CIMUCM/README.md) |

## Qué necesitas para abrir los proyectos

- **Android Studio** (versión reciente) con un JDK compatible con Gradle (JDK 17 o superior).
- **Maven y JDK** solo para levantar los microservicios de la Evaluación 3.
- Un emulador o un teléfono Android para ejecutar las apps.

> En Android Studio se abre siempre la carpeta que contiene `settings.gradle.kts`, no la raíz de este repositorio.

## Evaluación 1: ejercicios de Kotlin

- **Qué hay dentro:** proyecto Gradle `ejercicios` con el código de los ejercicios en `src`.
- **Cómo verlo:** abre `Evaluacion1/Entrega 1` con Android Studio o IntelliJ IDEA y ejecuta los archivos desde `src`.

## Evaluación 2: CIMUCM con datos simulados

- **Qué hay dentro:** primera versión de la app del Centro UC de Innovación en Madera (caso CIM UC). Pantallas de Inicio, Buscar, Oportunidades, Detalle, Favoritos y Contacto con validaciones, y pruebas unitarias. Los datos son locales y simulados.
- **Cómo ejecutarla:**
  1. Abre la carpeta `evaluacion 2/CIMUCM` en Android Studio.
  2. Espera a que termine la sincronización de Gradle.
  3. Elige un dispositivo y pulsa **Run ▶**.
- **Más detalles:** [`evaluacion 2/README.md`](evaluacion%202/README.md).

## Evaluación 3: CIMUCM con API externa y microservicios propios

- **Qué hay dentro:**
  - App Android con **Retrofit** que consume la API pública de Crossref.
  - Dos **microservicios Spring Boot** propios (`proyectos-service` y `contactos-service`, con base de datos H2 y puertos 8081 y 8082).
  - CRUD remoto de proyectos y solicitudes de contacto, con estados de carga y error.
  - **91 pruebas unitarias** (JUnit, MockK, coroutines-test) y pruebas de interfaz con Compose.
- **Estructura de la carpeta `evaluacion 3/cimucm-entrega/CIMUCM`:**
  - `app/`: aplicación Android.
  - `backend/`: microservicios Spring Boot.
  - `docs/`: distribución de tareas y evidencias.
  - `apk/`: APK de release firmado.
- **Cómo ejecutarla:**
  1. Levanta cada microservicio en una terminal distinta:
     ```
     cd "evaluacion 3/cimucm-entrega/CIMUCM/backend/proyectos-service"
     mvn spring-boot:run
     ```
     ```
     cd "evaluacion 3/cimucm-entrega/CIMUCM/backend/contactos-service"
     mvn spring-boot:run
     ```
  2. Abre `evaluacion 3/cimucm-entrega/CIMUCM` en Android Studio y ejecuta la app (**Run ▶**).
  3. Para correr las pruebas unitarias: clic derecho en `app/src/test` y **Run Tests**.
- **Más detalles:** [`evaluacion 3/cimucm-entrega/CIMUCM/README.md`](evaluacion%203/cimucm-entrega/CIMUCM/README.md).

## Convenciones del repositorio

- Cada evaluación se trabajó en su propia carpeta y los cambios se integraron con Pull Requests.
- Los mensajes de commit siguen el estilo `tipo(ámbito): descripción` (`feat`, `fix`, `test`, `docs`, `chore`).
- Las carpetas generadas (`build`, `target`) no se suben. La llave de firma de la Evaluación 3 sí se incluye, porque la pauta la exige junto al APK firmado.

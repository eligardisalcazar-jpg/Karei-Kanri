# Karei Kanri – Sistema de alquiler de lavadoras
**Evidencia de codificación – Rol 2: Módulo de Consulta de Lavadoras y Proceso de Reserva**
Autor: Eligardis Segundo Rivera Alcázar

Listado de lavadoras disponibles y creación de reservas, implementado en tres plataformas con frameworks de Java.

| Carpeta | Plataforma | Tecnología |
|---|---|---|
| `backend-web/` | Backend (API REST) + Web | Spring Boot 3, Spring Data JPA, Thymeleaf |
| `movil-android/` | Móvil | Android (Java), Retrofit |
| `escritorio-javafx/` | Stand alone (escritorio) | JavaFX, java.net.http |
| `database/` | Base de datos | Scripts MySQL y SQL Server |

## Ejecución
1. Crear la BD con el script de `database/` (MySQL o SQL Server). También se puede dejar que JPA cree las tablas (`ddl-auto=update`).
2. Backend + web: `cd backend-web`, luego `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` (o `sqlserver`). Ajustar usuario/clave en `application-*.properties`.
   - Web: http://localhost:8080/panel
   - API: http://localhost:8080/api/lavadoras
3. Escritorio: `cd escritorio-javafx` y `mvn javafx:run` (con el backend activo).
4. Móvil: abrir `movil-android` en Android Studio y ejecutar (el emulador accede al backend por `10.0.2.2:8080`).

## Endpoints
- `GET  /api/lavadoras?estado=DISPONIBLE&q=washmax`
- `GET  /api/lavadoras/resumen`
- `POST /api/reservas` → `{"lavadoraId":1,"nombreCliente":"Ana","fechaInicio":"2026-10-21","fechaFin":"2026-10-23"}`
Control de versiones:
Rama de trabajo: desarrollo.
Proyecto: Karei Kanri.
Herramienta utilizada: Git y GitHub.




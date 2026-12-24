# Changelog

Todas las mejoras relevantes de este proyecto están documentadas en este archivo.

## [2.0.0] - 2026-12-24

### Agregado
- **Seguridad JWT + BCrypt:** Autenticación stateless con tokens JWT (`jjwt`), cifrado de contraseñas con `BCryptPasswordEncoder`, control de acceso basado en roles (`ROLE_EMPLEADO`, `ROLE_PROFESOR`) y recuperación de contraseña protegida con token JWT temporal (`PASSWORD_RESET`, 10 min).
- **Documentación OpenAPI / Swagger UI:** Disponible en `/swagger-ui.html` con soporte de autorización Bearer.
- **Manejo global de errores:** `@RestControllerAdvice` devolviendo respuestas JSON estructuradas (`ApiErrorResponse`) con códigos HTTP semánticos (`400`, `401`, `403`, `404`, `409`).
- **Validación de entradas:** Jakarta Bean Validation (`@Valid`) en DTOs de autenticación, matrícula y pagos.
- **Infraestructura Docker & CI:** `docker-compose.yml` (SQL Server 2022 + auto-inicialización idempotente + Backend + Frontend Nginx) y workflow de GitHub Actions CI.
- **Suite de pruebas automatizadas:** 18 tests unitarios y WebMvc (`JUnit 5`, `Mockito`, `MockMvc`) cubriendo JWT, tokens de recuperación, login BCrypt, reglas de matrícula, cálculo de moras y seguridad de endpoints.
- **Documentación visual y Postman:** Capturas reales en `docs/screenshots/` y colección [Colegio_Habitch_API_v2.postman_collection.json](docs/postman/Colegio_Habitch_API_v2.postman_collection.json).

### Refactorizado
- **Estructura de monorepo:** Consolidación en `backend/`, `frontend/`, `database/` y `docs/`, eliminando carpetas duplicadas y archivos residuales.
- **Backend en capas:** División de `ColegioController` en controladores por dominio (`AuthController`, `MatriculaController`, `PagoController`, `HorarioController`, `HealthController`) y extracción de SQL a repositorios JDBC dedicados.
- **Frontend modular:** Extracción de CSS/JS inline hacia `css/` y `js/pages/`, creación de `js/core/` (`config.js`, `auth.js`, `api.js`, `alerts.js`) y eliminación de scripts de plantilla obsoletos.
- **Scripts SQL en UTF-8:** Conversión de esquema y datos iniciales a UTF-8 con contraseñas pre-hasheadas en BCrypt y años académicos extendidos hasta 2027.

### Corregido
- Cálculo secuencial de cuota en `PagoService` independiente de huecos en IDs identity.
- Tolerancia decimal en comparación de importes de pago.
- Posibles `NullPointerException` en el pivote de horarios JSON cuando existían franjas libres.

## [1.0.0-academic] - Entrega Universitaria Original
- Versión funcional original presentada para el curso de Programación Orientada a Objetos (Grupo 3 - FIIS UNI).

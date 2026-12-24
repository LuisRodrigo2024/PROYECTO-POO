# Arquitectura del Sistema — Colegio Habitch

## 1. Vista General

El sistema sigue una arquitectura desacoplada de **3 niveles** orquestada con Docker Compose:

```mermaid
flowchart LR
    Browser["Navegador Web"] --> Nginx["Frontend (Nginx :80)<br/>HTML/CSS/JS Modular"]
    Nginx -->|"/ (estáticos)"| Static["Portal, Login, Dashboards"]
    Nginx -->|"/api/* (reverse proxy)"| API["Backend Spring Boot 3 (:8080)<br/>JWT + BCrypt + JDBC"]
    API -->|"JDBC / TCP 1433"| DB["SQL Server 2022<br/>BDCOLEGIO"]
```

## 2. Arquitectura por Capas del Backend

| Capa | Paquete | Responsabilidad |
| :--- | :--- | :--- |
| **Configuración** | `pe.edu.uni.ProyectoColegio.config` | Spring Security stateless, CORS configurable por entorno, OpenAPI/Swagger, propiedades JWT. |
| **Seguridad** | `pe.edu.uni.ProyectoColegio.security` | Generación/validación de JWT (`JwtService`), filtro `JwtAuthenticationFilter`, respuestas JSON 401/403. |
| **Controladores** | `pe.edu.uni.ProyectoColegio.controller` | Endpoints REST separados por dominio (`Auth`, `Matricula`, `Pago`, `Horario`, `Health`) con `@Valid`. |
| **Excepciones** | `pe.edu.uni.ProyectoColegio.exception` | `@RestControllerAdvice` (`GlobalExceptionHandler`) que normaliza errores en `ApiErrorResponse`. |
| **Servicios** | `pe.edu.uni.ProyectoColegio.service` | Reglas de negocio transaccionales (`@Transactional`), cálculo de moras, beneficios y generación de cronogramas. |
| **Repositorios** | `pe.edu.uni.ProyectoColegio.repository` | Consultas JDBC parametrizadas desacopladas de los servicios para facilitar pruebas unitarias. |

## 3. Flujo de Autenticación y Autorización

1. El cliente envía `POST /api/colegio/login` con JSON `{ "usuario": "...", "clave": "..." }`.
2. `LoginService` consulta `AuthRepository` (`EMPLEADO` o `PROFESOR`) y valida el hash BCrypt mediante `PasswordEncoder.matches`.
3. `JwtService` emite un token firmado con HMAC-SHA (`HS256`) que incluye `codigo`, `rol` (`EMPLEADO` o `PROFESOR`), `posicion`, `nombre` y `apellido`.
4. Las peticiones posteriores envían `Authorization: Bearer <token>`.
5. `SecurityConfig` restringe matrícula, pagos y consulta de secciones a `ROLE_EMPLEADO`, y los horarios docentes a `ROLE_PROFESOR` / `ROLE_EMPLEADO`.
6. **Recuperación de contraseña:** `POST /api/colegio/validar/datos` valida DNI y correo y emite un JWT temporal (`purpose = PASSWORD_RESET`, TTL 10 min) requerido por `POST /api/colegio/cambiar/contrasena`. Un token de recuperación no es aceptado como Bearer de sesión ni viceversa.

## 4. Reglas de Negocio Clave

- **Matrícula:**
  - Solo permite fechas en enero o febrero del año académico de la sección.
  - Valida disponibilidad de vacantes (`sec_vacantes - sec_matriculados > 0`) y evita doble matrícula en el mismo año.
  - Para alumnos con matrículas previas, exige continuidad de grado (mismo grado o inmediato superior).
  - Calcula automáticamente el monto según beneficio (`REGULAR`: 100%, `MEDIABECA`: 50%, `BECA`: 0%) y genera **11 cuotas** (Matrícula a fin de febrero + Pensiones marzo–diciembre).
- **Pagos:**
  - Exige matrícula activa (`mat_estado = 1`) y pago en **orden secuencial estricto** de cuotas.
  - Aplica mora diaria del **5% (`0.05`)** sobre el monto base por cada día posterior a `cro_fecha_prog`.

## 5. Arquitectura del Frontend

- **`js/core/config.js`:** Detecta automáticamente si corre detrás de Nginx (`/api/colegio`) o en servidor local (`http://localhost:8080/api/colegio`).
- **`js/core/auth.js`:** Gestiona el JWT en `localStorage` y aplica guardas por rol en `main.html` (Administrativo) y `profesor.html` (Docente).
- **`js/core/api.js`:** Cliente `fetch` unificado que adjunta el header `Bearer`, interpreta `ApiErrorResponse` y redirige ante sesiones expiradas (`401`).
- **`js/pages/*.js` + `pages/*.html`:** Módulos independientes cargados bajo demanda en el contenedor principal del dashboard sin conflictos de scripts ni estilos.

# Sistema de Gestión Académica — Colegio Habitch

[![CI](https://github.com/LuisRodrigo2024/PROYECTO-POO/actions/workflows/ci.yml/badge.svg)](https://github.com/LuisRodrigo2024/PROYECTO-POO/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.6-brightgreen)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2022-red)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)

Plataforma web full-stack para la gestión integral de **matrículas**, **cronogramas y cobros de pensiones con cálculo automático de moras**, **consulta/exportación de horarios** y **recuperación de cuentas** con acceso diferenciado por rol (**Personal Administrativo** y **Docentes**).

> **Nota sobre la evolución del repositorio:** El proyecto nació como entrega universitaria en equipo ([tag `v1.0.0-academic`](../../releases/tag/v1.0.0-academic)) y fue refactorizado a una arquitectura modular de nivel profesional (`v2.0.0`) incorporando autenticación **JWT + BCrypt**, separación en capas, pruebas automatizadas, contenerización con **Docker Compose** y pipeline **CI en GitHub Actions**.

---

## Funcionalidades Principales

- **Autenticación y Seguridad:**
  - Login mediante **JWT (HMAC-SHA256)** y contraseñas cifradas con **BCrypt**.
  - Control de acceso por rol (`ROLE_EMPLEADO` y `ROLE_PROFESOR`) en backend y guardas de ruta en frontend.
  - Flujo de recuperación de contraseña validando DNI y correo electrónico.
- **Gestión de Matrículas (Rol Administrativo):**
  - Validación de vacantes disponibles, grado académico previo, año lectivo y ventana de matrícula (enero/febrero).
  - Cálculo de tarifas por beneficio (`REGULAR`, `MEDIABECA`, `BECA`) y generación automática del cronograma anual (11 cuotas).
- **Gestión de Pagos y Moras (Rol Administrativo):**
  - Consulta detallada del estado de cuotas (`PAGADO` / `PENDIENTE`) con cálculo automático de mora diaria (`5%` por día de atraso).
  - Registro transaccional de pagos validando orden estricto de cuotas e importe exacto.
- **Horarios Académicos (Administrativo y Docente):**
  - Visualización de matriz horaria semanal por sección o por docente y asignación curso-profesor.
  - Exportación directa a **PDF** desde el navegador (`jsPDF` + `AutoTable`).

---

## Stack Tecnológico

| Capa | Tecnologías |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.3.6 (Web, JDBC, Security, Validation), JJWT 0.12.6, Lombok, Springdoc OpenAPI (Swagger UI) |
| **Frontend** | HTML5, CSS3, JavaScript ES6+ modular, Bootstrap 5, SweetAlert2, jsPDF |
| **Base de Datos** | Microsoft SQL Server 2022 (`BDCOLEGIO`) |
| **Testing & Calidad** | JUnit 5, Mockito, Spring MockMvc |
| **Infraestructura** | Docker, Docker Compose, Nginx (reverse proxy), GitHub Actions CI |

---

## Estructura del Repositorio

```text
PROYECTO-POO/
├── .github/workflows/ci.yml   # Pipeline CI (Maven test + lint JS)
├── backend/                   # API REST Spring Boot 3 (controller, service, repository, security, dto, exception)
├── frontend/                  # Web modular (css, js/core, js/pages, pages, nginx.conf)
├── database/                  # Scripts UTF-8 (01-schema.sql, 02-seed.sql, init-db.sh) y modelo ERwin
├── docs/                      # Arquitectura, diagramas, colección Postman v2 y entregables
├── docker-compose.yml         # Orquestación completa (SQL Server + Init + API + Nginx)
├── .env.example               # Plantilla de variables de entorno
└── CHANGELOG.md               # Historial de versiones
```

Más detalle técnico en [docs/architecture.md](docs/architecture.md).

---

## Cómo Ejecutar el Proyecto

### Opción 1: Con Docker Compose (Recomendado)

Levanta **SQL Server 2022**, inicializa automáticamente el esquema/datos, compila el backend y sirve el frontend con Nginx en el puerto `80`:

```bash
cp .env.example .env
docker compose up --build
```

Accesos una vez levantado:
- **Aplicación Web:** http://localhost/
- **Swagger UI (OpenAPI):** http://localhost/swagger-ui.html
- **API Healthcheck:** http://localhost/api/colegio/health

### Opción 2: Ejecución Local (Sin Docker)

1. **Base de datos:** Ejecuta [database/01-schema.sql](database/01-schema.sql) y [database/02-seed.sql](database/02-seed.sql) en tu instancia de SQL Server.
2. **Backend:**
   ```bash
   export DB_HOST=localhost DB_PORT=1433 DB_NAME=BDCOLEGIO DB_USER=sa DB_PASSWORD=tu_password
   cd backend
   ./mvnw spring-boot:run
   ```
3. **Frontend:** Sirve la carpeta `frontend/` con cualquier servidor estático (por ejemplo `npx serve frontend -p 5500` o VS Code Live Server) y abre `http://localhost:5500/home.html`.

---

## Credenciales de Prueba (Seed)

Las contraseñas en `database/02-seed.sql` están almacenadas con **BCrypt**:

| Rol | Usuario | Contraseña | Portal |
| :--- | :--- | :--- | :--- |
| **Empleado (Administrativo)** | `cgomez` | `987654` | [main.html](frontend/main.html) |
| **Empleado (Administrativo)** | `alopez` | `876543` | [main.html](frontend/main.html) |
| **Profesor** | `aramirez` | `123456` | [profesor.html](frontend/profesor.html) |
| **Profesor** | `mquispe` | `234567` | [profesor.html](frontend/profesor.html) |

---

## Capturas y Diagrama de Base de Datos

| Portal Institucional | Inicio de Sesión (JWT + BCrypt) |
| :---: | :---: |
| ![Portal Colegio Habitch](docs/screenshots/02-home.png) | ![Login Colegio Habitch](docs/screenshots/01-login.png) |

| Documentación OpenAPI / Swagger UI | Modelo Entidad-Relación (`BDCOLEGIO`) |
| :---: | :---: |
| ![Swagger UI](docs/screenshots/03-swagger-ui.png) | ![Modelo ER](docs/diagrams/Proyecto%20Modelo.png) |

---

## Pruebas y Documentación de API

Ejecutar la suite de pruebas unitarias y de seguridad (18 tests con JUnit 5, Mockito y MockMvc):

```bash
cd backend
./mvnw test
```

- **Swagger UI:** `/swagger-ui.html` (autenticar usando el botón *Authorize* con el JWT obtenido en `POST /api/colegio/login`).
- **Postman:** Importa [docs/postman/Colegio_Habitch_API_v2.postman_collection.json](docs/postman/Colegio_Habitch_API_v2.postman_collection.json) (captura automáticamente el `jwtToken` y el `resetToken`).

---

## Autores y Créditos

Proyecto originalmente desarrollado en el curso de Programación Orientada a Objetos (FIIS - UNI):
- **Nuñez Principe, Luis Rodrigo** — Refactorización v2.0, arquitectura full-stack, seguridad JWT/BCrypt, pruebas, Docker y CI.
- Canales Lujan, Adolfo Alexander
- Diaz Ordoñez, Alexander
- Martinez Arista, Gabriel Gibson
- Pacotaipe Huacles, Daniel Elias

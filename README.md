# TextilClear — Backend RESTful API

API RESTful de la plataforma **TextilClear** para la liquidación segura de sobrestock textil (Trabajo Final — Arquitectura de Aplicaciones Web, UPC — Grupo 04).

## Stack Tecnológico
- **Java 17** & **Spring Boot 3.2.5**
- **Spring Security + JWT** (Control de acceso basado en roles: `ADMIN`, `FABRICANTE`, `COMPRADOR`, `CONDUCTOR`)
- **Spring Data JPA / Hibernate** (`ddl-auto=validate` sobre esquema `tx`)
- **PostgreSQL / Supabase** (scripts en `/sql`)
- **Springdoc OpenAPI / Swagger UI** (`/swagger-ui.html`)

## Scripts de Base de Datos (`/sql`)
1. `sql/01_create_database.sql` — Creación de base de datos local (`textilclear_db`). *(En Supabase omitir este archivo y usar la BD por defecto `postgres`).*
2. `sql/02_create_schema_and_tables.sql` — Esquema `tx`, tablas, claves foráneas y restricciones `CHECK`.
3. `sql/03_indexes_and_views.sql` — Índices de rendimiento y vistas de reportes.
4. `sql/04_seed_data.sql` — Datos semilla realistas (Gamarra / Lima) con usuarios demo.

## Variables de Entorno para Despliegue
| Variable | Descripción | Ejemplo |
| --- | --- | --- |
| `DB_URL` | JDBC URL de PostgreSQL / Supabase | `jdbc:postgresql://<host>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | Usuario de base de datos | `postgres.<project-ref>` |
| `DB_PASSWORD` | Contraseña de base de datos | `********` |
| `JWT_SECRET` | Clave secreta HMAC-SHA256 (>= 32 chars) | `********` |
| `PORT` | Puerto HTTP (opcional, default `8080`) | `8080` |

## Ejecución Local
```bash
./mvnw spring-boot:run
```
Documentación interactiva disponible en: `http://localhost:8080/swagger-ui.html`

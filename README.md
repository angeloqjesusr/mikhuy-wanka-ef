# Mikhuy Wanka — Plataforma Web de Rescate y Donación de Alimentos (Huancayo, Junín)

Proyecto de **Evaluación Final — Programación Web (Plan 2024)** | Universidad Continental  
**Autor:** Angelo Jesús Quintana Rosales  
**Docente:** Ing. Christian Alonso Vega Cervantes

## 1. Propósito Social
**Mikhuy Wanka** conecta comercios, panaderías y puestos de mercados de **Huancayo, El Tambo y Chilca** con **comedores populares y ollas comunes**, rescatando alimentos próximos a vencer antes de convertirse en desperdicio y garantizando trazabilidad, inocuidad y acceso equitativo.

## 2. Arquitectura y Seguridad Web (Unidad 4)
- **Framework MVC:** Java 21 LTS + Spring Boot 3.3.5 + Thymeleaf + Bootstrap 5.3.3 (Responsive y accesible).
- **Persistencia:** Spring Data JPA / Hibernate ORM + PostgreSQL 16 (`mikhuy_wanka_db`) + `docker-compose.yml` + `script.sql`.
- **Seguridad Aplicada (OWASP & Zero Trust):**
  - Autenticación y autorización **RBAC** (`ADMIN`, `DONANTE`, `COMEDOR`) con denegación por defecto.
  - Cifrado de contraseñas con **BCrypt** (factor 10).
  - Protección **CSRF** habilitada en todos los formularios POST.
  - Prevención de **XSS** mediante escapado automático `th:text` y cabecera `Content-Security-Policy (CSP)`.
  - Prevención de **SQL Injection** mediante consultas JPQL parametrizadas.
  - Contramedida **anti-IDOR** en capa de servicio verificando propiedad de lotes y reservas.
  - **Bitácora de Auditoría de Seguridad** (No Repudio) para logins, mutaciones y bloqueos.

## 3. Ejecución Local (Windows / VS Code + PostgreSQL 16)
1. Crear la base de datos `mikhuy_wanka_db` en PostgreSQL (puerto `5432`, usuario `postgres`, clave `admin123`) o ejecutar `docker compose up -d`.
2. (Opcional) Ejecutar `script.sql` en DBeaver sobre `mikhuy_wanka_db`.
3. Abrir la carpeta `mikhuy-wanka` en Visual Studio Code y ejecutar `MikhuyWankaApplication.java` (o `mvn spring-boot:run`).
4. Ingresar en el navegador a: `http://localhost:8080`

## 4. Cuentas Demostrativas RBAC
| Rol | Correo | Contraseña |
| :--- | :--- | :--- |
| Administrador | `admin@mikhuywanka.pe` | `Admin2026*` |
| Comercio Donante | `donante@mikhuywanka.pe` | `Donante2026*` |
| Comedor Popular | `comedor@mikhuywanka.pe` | `Comedor2026*` |

## 5. Licencias de Software de Terceros (Propiedad Intelectual)
| Componente | Versión | Licencia |
| :--- | :--- | :--- |
| Spring Boot / Spring Security / Spring Data JPA | 3.3.5 | Apache License 2.0 |
| Thymeleaf | 3.1.x | Apache License 2.0 |
| Hibernate ORM | 6.5.x | LGPL 2.1 |
| PostgreSQL & Driver JDBC | 16 / 42.7 | PostgreSQL License / BSD-2-Clause |
| Bootstrap & Bootstrap Icons | 5.3.3 / 1.11.3 | MIT License |
| Eclipse Temurin OpenJDK | 21 LTS | GPLv2 con Classpath Exception |

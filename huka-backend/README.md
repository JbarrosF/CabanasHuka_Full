# Cabañas Huka – Backend (Spring Boot)

API REST con Spring Boot 3, JPA, MySQL, Spring Security + JWT y Swagger.

## Ejecutar
Requisitos: Java 17+, Maven.

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Admin inicial: `admin@huka.com` / `Admin123!` (cambiable con ADMIN_EMAIL / ADMIN_PASSWORD)
- URL Base de Datos h2: jdbc:h2:mem:huka (para pruebas)

## Endpoints
| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Público |
| GET | /api/cabanas, /api/cabanas/{id} | Público |
| POST/PUT/DELETE | /api/cabanas, /api/cabanas/{id} | ADMIN |
| PATCH | /api/cabanas/{id}/estado | ADMIN |
| POST | /api/reservas | Público (invitado o logueado) |
| GET | /api/reservas | ADMIN |
| GET | /api/reservas/mis | Logueado |
| GET | /api/reservas/{id} | Dueño o ADMIN |
| PATCH | /api/reservas/{id}/cancelar | Dueño o ADMIN |
| PATCH | /api/reservas/{id}/estado | ADMIN |
| DELETE | /api/reservas/{id} | ADMIN |

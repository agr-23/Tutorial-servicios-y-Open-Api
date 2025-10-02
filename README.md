# Products API

API REST de ejemplo para el taller de **Servicios REST con Spring Boot**. Incluye:
- Arquitectura por capas (Controller → Service → Repository)
- DTOs y mapper
- Validaciones y manejo global de errores
- Paginación con metadatos
- Documentación con OpenAPI/Swagger
- Base en memoria H2 con datos de ejemplo

## Quickstart
```bash
mvn spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
# H2 Console:  http://localhost:8080/h2-console (JDBC: jdbc:h2:mem:productsdb)
```

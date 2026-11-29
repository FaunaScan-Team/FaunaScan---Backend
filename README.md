# FaunaScan Perú · API REST

API REST de FaunaScan Perú, la plataforma para registrar, identificar y monitorear avistamientos de fauna silvestre en el Perú.

**API desplegada:** https://faunascan.cloud-ip.cc/api  
**Documentación (Swagger):** https://faunascan.cloud-ip.cc/swagger-ui.html  
**Aplicación web:** https://faunascan.cloud-ip.cc ([repositorio del frontend](https://github.com/FaunaScan-Team/FaunaScan-frontend))

## Tecnologías

* Java 21 y Spring Boot 4 (Maven, con Maven Wrapper `mvnw`)
* Spring Data JPA (Hibernate) y PostgreSQL
* Spring Security con JWT (jjwt) y contraseñas cifradas con BCrypt
* ModelMapper (entidad ↔ DTO), Lombok, Bean Validation
* springdoc-openapi (Swagger), OpenPDF (reportes en PDF)
* Google Gemini (identificación de especies a partir de una foto)
* JUnit 5 y Mockito (pruebas unitarias)

## Arquitectura

Monolito en capas, en el paquete `com.upc.faunascan`:

```
Controllers/   Endpoints REST (@RestController, @PreAuthorize)
Services/      Interfaces de la lógica de negocio
ServiceImpl/   Implementación de la lógica (@Service)
Repositories/  Acceso a datos (JpaRepository, query methods y @Query JPQL)
Entities/      Tablas (@Entity)
dto/           Objetos que viajan por la API
security/      JWT: configuración, filtro, utilidades y reglas de permisos
exceptions/    Manejo global de errores (@RestControllerAdvice)
config/        ModelMapper, Swagger y tareas programadas (recordatorios)
```

16 controladores y 98 endpoints. Recorrido de una petición: `Controller → Service → ServiceImpl → Repository → PostgreSQL`, y la respuesta vuelve como DTO en JSON.

## Seguridad

* `POST /api/auth/login` devuelve un JWT (HS512, vence a los 20 minutos) con el correo, el rol y el id del usuario.
* Cada petición lleva `Authorization: Bearer <token>`. `JwtRequestFilter` valida el token y registra al usuario en el `SecurityContextHolder`.
* Solo son públicos el login, el registro, la recuperación de contraseña, Swagger y `/api/health`. El resto exige token.
* Permisos por rol y por dueño con `@PreAuthorize`, por ejemplo `hasAnyRole('INVESTIGADOR', 'ADMIN')` o `@autorizacion.esDuenoAvistamiento(#id)`.
* Roles: `ROLE_VOLUNTARIO`, `ROLE_INVESTIGADOR` (aprobado por el administrador al revisar su credencial) y `ROLE_ADMIN`.

## Ejecución local

1. Crear una base vacía en PostgreSQL (por ejemplo `FaunaScanDB`).
2. Copiar `.env.example` como `.env` y completar los valores. El archivo `.env` no se sube al repositorio.

```
DB_URL=jdbc:postgresql://localhost:5432/FaunaScanDB
DB_USERNAME=postgres
DB_PASSWORD=...
JWT_SECRET=...            # Base64 de al menos 64 bytes
FRONTEND_URL=http://localhost:4200
GEMINI_API_KEY=...        # clave de Google AI Studio
GEMINI_MODEL=gemini-3.5-flash-lite
```

3. Levantar la API (Hibernate crea las tablas con `ddl-auto=update`):

```bash
./mvnw spring-boot:run      # http://localhost:8080/api
./mvnw test                 # pruebas unitarias
```

4. Cargar los datos de prueba en este orden: `src/main/resources/import.sql`, `datos-demo.sql` y `datos-catalogo-peru.sql` (50 especies peruanas, zonas, usuarios y avistamientos de prueba).

## Despliegue (AWS EC2)

* `Dockerfile` multi-etapa: compila con `maven:3.9-eclipse-temurin-21` y ejecuta el `.jar` con `eclipse-temurin:21-jre` (Tomcat embebido en el puerto 8080).
* `docker-compose.yaml`: contenedor `faunascan-app` (puerto 6868 → 8080) y `faunascan-db` (PostgreSQL 16, volumen `db_data`) en la red `faunascan-network`. Los secretos se leen del `.env` del servidor.
* Servidor Ubuntu 24.04 con IP elástica y dominio `faunascan.cloud-ip.cc`. Un nginx en el servidor atiende HTTPS (Let's Encrypt) y envía `/api/` y Swagger al puerto 6868.
* Actualizar: `git pull origin main` y `docker compose up --build -d`.

## Equipo

* Aguilar Untiveros, Nohelia Socorro
* Amaya Suni, Estefany Milagros
* Añamuro Hilasaca, Sebastian Isaac
* Suarez Simeon, Sebastián Moises
* Villar Aguilar, Rosmery Catherine

Proyecto desarrollado para el curso **1ASI0705 – Arquitectura de Aplicaciones Web**, Universidad Peruana de Ciencias Aplicadas (UPC).

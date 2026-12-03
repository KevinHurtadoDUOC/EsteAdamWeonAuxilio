# SonidoVivo BackEnd API

API REST desarrollada con **Spring Boot 4.1.2**, **Java 21**, **Spring Security (JWT + Refresh Token)**, **Spring Data JPA**, **MySQL** y **Swagger / OpenAPI**.

## Requisitos previos

- **JDK 21** instalado.
- **MySQL Server** corriendo en `localhost:3306` (la base `sonido_vivo` se crea automáticamente gracias a `createDatabaseIfNotExist=true` si el usuario tiene permisos).

## Configuración

En `src/main/resources/application.properties` existen valores por defecto para desarrollo local:

- Base de datos: `jdbc:mysql://localhost:3306/sonido_vivo?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`
- Usuario MySQL: `root` (sin contraseña por defecto)
- Puerto: `8080`
- Secreto JWT de desarrollo: configurado en `application.properties` y sobrescribible mediante `.env` o variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JPA_SHOW_SQL`).

## Ejecución

Desde la carpeta `backends/SonidoVivo_BackEnd/SonidoVivo_BackEnd`:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI estará disponible en `http://localhost:8080/swagger-ui.html`.

## Datos iniciales (Seed)

Al iniciar, `DataInitializer` carga de forma idempotente:

- **10 categorías** y **51 productos** del catálogo de SonidoVivo.
- **Cuentas de prueba**:
  - Administrador: `admin@sonidovivo.cl` / `Admin123`
  - Vendedor: `vendedor@sonidovivo.cl` / `Vendedor123`
  - Cliente: `cliente@sonidovivo.cl` / `Cliente123`

## Endpoints principales

- **Autenticación** (`/api/auth` y `/api/v1/auth`):
  - `POST /register` (registro público, crea rol `CLIENTE`)
  - `POST /login` (retorna JWT + `refreshToken`)
  - `POST /refresh` (rotación de refresh token)
  - `POST /logout` (revocación de refresh token)
  - `GET /me` y `PUT /profile`
- **Catálogo** (`/api/v1/productos`, `/api/v1/categorias`):
  - `GET` público, `POST`/`PUT`/`DELETE` solo `ADMINISTRADOR`
  - `PATCH /api/v1/productos/{id}/stock` (`VENDEDOR` o `ADMINISTRADOR`)
- **Pedidos / Compras** (`/api/v1/pedidos` y `/api/v1/compras`):
  - `POST /` (`CLIENTE`, `VENDEDOR`)
  - `GET /mis-pedidos`, `GET /mis-compras` (`CLIENTE`, `VENDEDOR`)
  - `GET /` (`ADMINISTRADOR`)
  - `PATCH /{id}/estado` (`ADMINISTRADOR`)
- **Administración y Reportes** (`/api/v1/admin`):
  - `GET /dashboard`, `GET /reportes?periodo=SEMANA|MES|ANIO`
  - `GET/POST/PUT/PATCH/DELETE /usuarios`

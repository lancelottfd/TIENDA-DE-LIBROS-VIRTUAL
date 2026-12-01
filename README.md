# Tienda de Libros Virtual

Aplicación web para gestionar el inventario de una tienda de libros. Incluye autenticación con JWT, dos roles de usuario (administrador y cliente), CRUD de libros y registro de salidas de stock.

## Tecnologías

| Capa | Tecnología |
|------|------------|
| Backend | Java 17, Spring Boot 3.5.5, Spring Security, Spring Data JPA |
| Base de datos | MySQL 8 |
| Frontend | Angular (componentes standalone), Vitest |
| Autenticación | JWT (stateless) + BCrypt |
| Despliegue | Docker y Docker Compose |

## Arquitectura

```
┌─────────────────┐   HTTP + JWT   ┌──────────────────┐   JPA   ┌─────────┐
│ Angular (:4200) │ ─────────────► │ Spring Boot      │ ──────► │  MySQL  │
│ Nginx en Docker │ ◄───────────── │ API REST (:8080) │ ◄────── │ (:3306) │
└─────────────────┘      JSON      └──────────────────┘         └─────────┘
```

Estructura del repositorio:

```
├── docker-compose.yml                    # levanta los 3 servicios
├── Tienda_Libros_Postman_Collection.json # colección de pruebas de la API
├── docs/                                 # evidencia end-to-end y consultas SQL
├── tienda-libros-intellij/               # backend (Spring Boot)
│   └── src/main/java/com/tiendalibros/
│       ├── controller/   # AuthController, LibroController
│       ├── service/      # AuthService, LibroService
│       ├── repository/   # acceso a datos (JPA)
│       ├── model/        # Libro, Usuario, MovimientoInventario, Rol
│       ├── dto/          # LoginRequest, RegisterRequest, AuthResponse
│       ├── security/     # JWT, filtro, SecurityConfig, DataInitializer
│       └── exception/    # GlobalExceptionHandler, ConflictoException
└── tienda-libros-frontend/               # frontend (Angular)
    └── src/app/
        ├── components/   # login, register, navbar, libros-lista, libro-form, toast
        ├── services/     # auth, libro, notificacion
        ├── guards/       # authGuard, adminGuard
        ├── interceptors/ # agrega el token JWT a cada petición
        └── utils/        # traducción de errores HTTP a mensajes
```

## Cómo ejecutar

### Opción A: con Docker (recomendada)

Requisitos: Docker Desktop. Desde la raíz del proyecto:

```bash
docker compose up --build
```

| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:4200 |
| Backend (API) | http://localhost:8080 |
| MySQL | localhost:3307 (usuario `root`) |

La base de datos `tienda_libros` se crea automáticamente. Para apagar todo:

```bash
docker compose down        # conserva los datos
docker compose down -v     # borra también la base de datos
```

### Opción B: manual (para desarrollo)

Requisitos: JDK 17, Maven, Node.js 22 y MySQL 8.

**Backend** (carpeta `tienda-libros-intellij`):

1. Define la variable de entorno `DB_PASSWORD` con la contraseña de tu MySQL local. En IntelliJ: *Run → Edit Configurations → Environment variables*.
2. Ejecuta `TiendaLibrosApplication` (o `mvn spring-boot:run`). La base `tienda_libros` se crea sola.

**Frontend** (carpeta `tienda-libros-frontend`):

```bash
npm install
npm start
```

Abre http://localhost:4200.

### Variables de entorno del backend

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/tienda_libros?...` |
| `DB_USERNAME` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | (vacía) |
| `JWT_SECRET` | Clave de firma del JWT (mínimo 32 caracteres) | clave de desarrollo |

## Credenciales de demostración

Se crean solas al iniciar el backend (contraseñas guardadas con BCrypt):

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `admin` | `admin123` | ADMIN |
| `cliente` | `cliente123` | CLIENTE |

Cualquier usuario que se registre desde la pantalla de registro recibe siempre el rol CLIENTE.

## Funcionalidades

- **Login y registro** con token JWT.
- **Catálogo de libros** visible para ADMIN y CLIENTE.
- **Crear, editar y eliminar libros**: solo ADMIN.
- **Comprar** (registrar una salida de stock): ADMIN y CLIENTE. Descuenta el stock y guarda un movimiento de inventario de tipo `SALIDA`.
- **Consulta de stock bajo** por API: solo ADMIN.

Rutas del frontend: `/login`, `/register`, `/libros`, `/libros/nuevo` (ADMIN) y `/libros/editar/:id` (ADMIN).

## API REST

| Método | Ruta | Acceso |
|--------|------|--------|
| POST | `/api/auth/login` | Público |
| POST | `/api/auth/register` | Público (crea CLIENTE) |
| GET | `/api/libros` | ADMIN, CLIENTE |
| GET | `/api/libros/{id}` | ADMIN, CLIENTE |
| POST | `/api/libros/{id}/salida?cantidad=n` | ADMIN, CLIENTE |
| GET | `/api/libros/stock-bajo?cantidad=n` | ADMIN |
| POST | `/api/libros` | ADMIN |
| PUT | `/api/libros/{id}` | ADMIN |
| DELETE | `/api/libros/{id}` | ADMIN |

Uso básico: hacer `POST /api/auth/login` con `{"username":"admin","password":"admin123"}`, tomar el `token` de la respuesta y enviarlo en las demás peticiones con el header `Authorization: Bearer <token>`.

### Códigos de respuesta

| Código | Cuándo ocurre |
|--------|---------------|
| 200 / 201 | Operación exitosa |
| 400 | Datos inválidos, cantidad menor o igual a cero o stock insuficiente |
| 401 | Sin token, token inválido o expirado, o credenciales incorrectas |
| 403 | Token válido pero sin el rol necesario |
| 404 | El libro no existe |
| 409 | Ya existe un libro con ese ISBN |
| 500 | Error interno (mensaje genérico, sin detalles internos) |

Los errores se devuelven siempre como JSON con la clave `mensaje`. En errores de validación (400) se agrega además `errores` con el detalle por campo.

## Pruebas

**Backend** (carpeta `tienda-libros-intellij`):

```bash
mvn test
```

- Unitarias: `JwtServiceTest`, `CustomUserDetailsServiceTest`, `AuthServiceTest`, `LibroServiceTest`.
- Seguridad y HTTP: `SeguridadRutasTest` (401/403/200 por rol), `CorsAngularTest`, `LibroControllerTest`.
- Integración (requieren MySQL con la base `tienda_libros_test`): `FlujoAutenticacionIntegrationTest`, `LibroRollbackIntegrationTest`, `LibroTransaccionTest`.

**Frontend** (carpeta `tienda-libros-frontend`):

```bash
npm test
```

Cubre la sesión y el JWT, el interceptor, los guards y la traducción de errores HTTP.

**Postman:** importar `Tienda_Libros_Postman_Collection.json` y ejecutarla con el Collection Runner, en orden. Los logins de la primera carpeta guardan los tokens `tokenAdmin` y `tokenCliente` automáticamente.

## Decisiones técnicas

- **JWT stateless:** el servidor no guarda sesiones. Cada petición lleva su token, que expira a la hora, y el frontend lo agrega con un interceptor.
- **Seguridad por rol en un solo lugar:** las reglas de acceso están en `SecurityConfig`. El frontend usa guards para ocultar pantallas, pero la protección real está en el backend.
- **Registro público siempre como CLIENTE:** nadie puede crear una cuenta ADMIN desde fuera.
- **Salida de stock transaccional:** descontar el stock y guardar el movimiento ocurren en una sola transacción. Si algo falla, no queda nada a medias (probado en `LibroRollbackIntegrationTest`).
- **Manejo de errores centralizado:** `GlobalExceptionHandler` traduce cada excepción a un código HTTP y un mensaje claro. El frontend los muestra como notificaciones.
- **ISBN único:** se controla en el servicio y también con una restricción en la base de datos.
- **CORS restringido** al origen del frontend (`http://localhost:4200`).
- **Configuración por variables de entorno:** la contraseña de la base de datos y la clave del JWT no se escriben fijas en el código.
- **Docker multi-etapa:** el backend se compila con Maven y corre sobre un JRE liviano. Angular se compila con Node y se sirve con Nginx.

## Documentación adicional

- [`docs/EVIDENCIA_END_TO_END.md`](docs/EVIDENCIA_END_TO_END.md): escenario de demostración, capturas sugeridas y problemas frecuentes.
- [`docs/consultas-evidencia.sql`](docs/consultas-evidencia.sql): consultas SQL para verificar los datos.
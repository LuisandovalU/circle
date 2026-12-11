# Circle — Agenda de Contactos Web (Multiusuario)

Proyecto final de la materia **Programación Web** (secuencia **5CM52**, Ingeniería en Informática, UPIICSA - IPN).

Aplicación web multiusuario construida con **Java 21**, **Spring Boot 3.2.5**, **Thymeleaf**, **Spring Data JPA**, **PostgreSQL**, **Bootstrap 5** (CDN) y **JavaScript modular**, con arquitectura por capas **Controller → Service → Repository**.

## Características principales

- **Acceso multiusuario seguro:**
  - Contraseñas guardadas con **BCrypt** (`spring-security-crypto`, sin Spring Security completo): el registro codifica el hash y el login busca por `username` y compara con `matches`.
  - Registro con validación de `username` único y `AuthenticationFilter` protegiendo las rutas privadas.
  - `/users` muestra **solo la cuenta propia**; editar/eliminar exige ser el dueño (`UserService.requireOwnAccount`).
  - Cookie de sesión `http-only` + `same-site=lax` (la opción `secure` queda comentada en `application.properties` hasta tener HTTPS).
- **CRUD RESTful completo** (`GET`, `POST`, `PUT`, `DELETE` con `_method` en formularios HTML):
  - `GET /contacts`, `GET /contacts/{id}`, `GET /contacts/new`, `POST /contacts`, `GET /contacts/{id}/edit`, `PUT /contacts/{id}`, `DELETE /contacts/{id}` (con confirmación en **modal** de Bootstrap, ya no existe `/destroy`).
  - **Aislamiento entre usuarios (requisito 4.5):** cada consulta filtra por el dueño (`findWithMethodsByIdAndUserId`, `findWithTypeByIdAndContactUserId`); un contacto ajeno se comporta como inexistente y el `@ControllerAdvice` redirige con mensaje.
  - Medios de contacto (`/contacts/{id}/methods`) filtrando únicamente tipos **activos** (`st_activo = true`) del catálogo `cag01_tipo_contacto`.
- **Validaciones (Etapa 2):**
  - El valor del medio se valida **según el tipo, por su nombre en el catálogo** (correo, teléfono, WhatsApp, dirección, web), no por un id fijo, con mensajes en español visibles en el formulario (`BindingResult` + `th:errors`, y el error de negocio permanece en el formulario sin perder lo capturado).
  - **Duplicados:** no se puede repetir el mismo valor para el mismo contacto **y el mismo tipo** (sin importar mayúsculas). El mismo número sí puede ser Teléfono móvil y WhatsApp a la vez, como en el seed. La misma regla está en BD con un índice único `(fk_id_contacto, fk_id_tipo, lower(tx_valor))`.
- **Experiencia de usuario (Circle UI):**
  - Navegación flotante tipo cápsula de vidrio en escritorio + cabecera minimalista y barra inferior fija en móvil (responsive).
  - **Circle Compass:** índice alfabético lateral A–Z con onda magnética, arrastre fluido, puntero flotante dinámico y `scroll-spy`.
  - Búsqueda tolerante a errores tipográficos en cliente (distancia de Levenshtein en `static/js/math/Algoritmos.js`) y filtro por tipo de medio.
  - Ficha de detalle con acciones sin API keys (`mailto:`, `tel:`, `wa.me`), mini mapa con OpenStreetMap Nominatim y avatares con respaldo offline.
  - Alertas visuales tipo toast con clases `alert alert-success/danger alert-dismissible` de Bootstrap (Etapa 6).

## Estructura del proyecto

```text
├── pom.xml
├── database/
│   ├── build.sql             # Crea la BD agenda-web desde cero (create + seed)
│   ├── create.sql            # Esquema: 4 tablas, FKs con ON DELETE CASCADE, índices y unicidad
│   ├── seed.sql              # Tipos de contacto, 2 usuarios (hashes BCrypt), 128 contactos y 414 medios
│   ├── migracion_etapa1.sql  # Bases viejas: texto plano -> BCrypt (pgcrypto)
│   └── migracion_etapa4.sql  # Bases viejas: índices + índice único de duplicados
└── src/main/java/mx/ipn/upiicsa/web/
    ├── App.java
    ├── security/             # AuthenticationFilter, @CurrentUser + resolver, PasswordEncoder (BCrypt)
    ├── common/exception/     # @ControllerAdvice global (AccessDenied / EntityNotFound)
    ├── controlacceso/        # ctrl (login, registro, usuarios), service, model, persistence
    └── contacts/             # ctrl + dto (formularios), service, model, persistence (entity, repository)
```

## Requisitos e instalación

- **Java 21**
- **Apache Maven 3.9+**
- **PostgreSQL 16**

### 1. Crear la base de datos (base nueva)

```bash
cd database
psql -U postgres -d postgres -f build.sql
```

Esto crea la base `agenda-web` con las 4 tablas y dos cuentas de prueba:

| Usuario | Contraseña | Contactos precargados |
|---|---|---|
| `hermes` | `prueba123` | 123 contactos (A–Z, 39 regiones) |
| `usuario2` | `prueba123` | 5 contactos aislados |

**Bases ya existentes** (anteriores a las mejoras): aplicar en orden, son idempotentes:

```bash
psql -h localhost -U agenda -d agenda-web -f migracion_etapa1.sql
psql -h localhost -U agenda -d agenda-web -f migracion_etapa4.sql
```

### 2. Compilar y ejecutar

```bash
mvn clean package -DskipTests
java -jar target/circle-agenda.jar
```

La aplicación estará disponible en **`http://localhost:8080`**. La conexión se configura por variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD` (en `application.properties` solo hay valores por defecto para desarrollo local).

### 3. Pruebas

```bash
mvn test
```

23 pruebas: servicios de contactos y de medios (validación por tipo, duplicados, aislamiento), BCrypt/login, cuenta propia y un MockMvc que demuestra que un usuario **no** puede ver contactos de otro (requisito 4.5).

## Decisiones de diseño

- **Controller → Service → Repository, sin Dao ni "Bs":** los controladores solo reciben, delegan y devuelven vista; la propiedad, la pertenencia medio–contacto y las validaciones viven en los servicios. Se eliminó el Dao por redundante frente a `JpaRepository`.
- **Usuario en sesión sin repetir código:** `@CurrentUser User` resuelto por `CurrentUserResolver` (`HandlerMethodArgumentResolver`), en lugar de `session.getAttribute(...)` en cada método.
- **URLs REST con id (`/contacts/{id}`):** se eliminó el slug ofuscado anterior porque la convención REST del curso pide rutas por id y el aislamiento ya se garantiza filtrando por dueño en cada consulta (no exponiendo datos ajenos).
- **JPA:** las relaciones (`@ManyToOne`/`@OneToMany`) son dueñas de las FK —sin `Integer` duplicados—, todo `LAZY`, con `JOIN FETCH` solo en listado y detalle para evitar N+1 (`spring.jpa.open-in-view=false`, el mapeo ocurre dentro de la transacción del servicio). Al actualizar se muta la entidad administrada (dirty checking), nunca se reemplaza la colección de medios.
- **Modelo vs. DTO:** `model/` son objetos planos que el servicio entrega a las vistas; los `ctrl/dto/` existen solo para formularios con validación (`@Valid` + `BindingResult`). Las entidades JPA quedan confinadas a persistencia/servicios.
- **3 capas renombradas con intención:** `service` en vez de `Bs` por la convención Spring pedida en la rúbrica.

## Despliegue en Azure (resumen)

La app corre en una VM Ubuntu con Java 21 y PostgreSQL; un servicio `systemd` ejecuta el jar (con `DB_*` desde un archivo de entorno fuera del repo) y nginx hace de reverse proxy hacia `127.0.0.1:8080`. Redespliegue: `mvn -q clean package` → copiar `target/circle-agenda.jar` a la VM → aplicar migraciones SQL si cambiaron → `sudo systemctl restart agenda`. Pendiente documentado: etiqueta DNS pública, HTTPS con certbot (y ahí sí `cookie.secure=true`), respaldo diario con `pg_dump` y alerta de presupuesto.

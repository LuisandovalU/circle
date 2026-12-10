# Circle — Agenda de Contactos Web (Multiusuario)

Proyecto final de la materia **Programación Web** (secuencia **5CM52**, Ingeniería en Informática, UPIICSA - IPN).

Aplicación web multiusuario construida con **Java 21**, **Spring Boot 3.2.5**, **Thymeleaf**, **Spring Data JPA**, **PostgreSQL**, **Bootstrap 5** y **JavaScript modular**, siguiendo la arquitectura de capas del repositorio oficial del curso (`27-1-programacion-web-5cm52`).

## Características principales

- **Control de acceso multiusuario:** inicio de sesión, registro con validación de `username` único, gestión de cuenta y `AuthenticationFilter` protegiendo todas las rutas privadas.
- **CRUD RESTful completo (`GET`, `POST`, `PUT`, `DELETE`):**
  - Contactos propios aislados por usuario en servidor (`findByIdAndIdUser`, bloqueando acceso cruzado / IDOR).
  - Medios de contacto asociados a cada contacto filtrando únicamente tipos activos (`st_activo = true`) del catálogo `cag01_tipo_contacto`.
  - **URLs canónicas con slug + token corto ofuscado** (`/contacts/akira-takahashi-59kgc`) mediante `ContactSlugCodec`, evitando exponer IDs secuenciales sin modificar el esquema de BD.
- **Experiencia de usuario (Circle UI):**
  - Navegación flotante tipo cápsula de vidrio en escritorio + cabecera minimalista con logo centrado y barra inferior fija en móvil.
  - **Circle Compass:** índice alfabético lateral A–Z con onda magnética, arrastre fluido, puntero flotante dinámico y `scroll-spy`.
  - Búsqueda tolerante a errores tipográficos en cliente (distancia de Levenshtein DP en `static/js/math/Algoritmos.js`) y filtro por tipo de medio.
  - Ficha de detalle con acciones directas sin API keys (`mailto:`, `tel:`, `wa.me`), mini mapa embebido con OpenStreetMap Nominatim y avatares con respaldo offline automático.
- **Calidad de código:** inyección por constructor (`@RequiredArgsConstructor` + `private final`) en todos los beans de Spring y compilación limpia con 0 warnings.

## Estructura del proyecto

```text
├── pom.xml
├── database/
│   ├── build.sql        # Crea la BD agenda-web, tablas y datos iniciales
│   ├── create.sql       # Esquema de 4 tablas con ON DELETE CASCADE
│   └── seed.sql         # Tipos de contacto (activos/inactivo), 2 usuarios, 128 contactos y 414 medios
└── src/main/
    ├── java/mx/ipn/upiicsa/web/
    │   ├── App.java
    │   ├── security/AuthenticationFilter.java
    │   ├── controlacceso/   # Login, registro y usuarios (ctrl, bs, persistence)
    │   └── contacts/        # Contactos, medios, catálogo y ContactSlugCodec
    └── resources/
        ├── application.properties
        ├── templates/       # Vistas Thymeleaf
        └── static/          # CSS, JS, íconos y logo
```

## Requisitos e instalación

- **Java 21**
- **Apache Maven 3.9+**
- **PostgreSQL 16**

### 1. Crear la base de datos

```bash
cd database
psql -U postgres -d postgres -f build.sql
```

Esto crea la base `agenda-web` con las 4 tablas y dos cuentas de prueba:

| Usuario | Contraseña | Contactos precargados |
|---|---|---|
| `hermes` | `prueba123` | 123 contactos (A–Z, 39 regiones) |
| `usuario2` | `prueba123` | 5 contactos aislados |

### 2. Compilar y ejecutar

```bash
mvn clean package -DskipTests
java -jar target/circle-agenda.jar
```

La aplicación estará disponible en **`http://localhost:8080`**.

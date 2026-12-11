<div align="center">

<img src="src/main/resources/static/img/logo.png" alt="Circle" width="120" />

# Circle — Agenda de Contactos Web

**Tu círculo, en un solo lugar.** Agenda personal multiusuario con contactos, medios de contacto validados por tipo, mapa interactivo y búsqueda tolerante a errores.

Proyecto final de **Programación Web · 5CM52** — Ingeniería en Informática, UPIICSA-IPN

<img src="docs/images/contactos.png" alt="Circle: lista de contactos agrupada por letra con Circle Compass, búsqueda y alertas Bootstrap" width="900" />

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)](https://getbootstrap.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)
[![Tests](https://img.shields.io/badge/Tests-24_passing-brightgreen?style=for-the-badge&logo=junit5&logoColor=white)](#pruebas)
[![Azure](https://img.shields.io/badge/Azure_VM-Mexico_Central-0078D4?style=for-the-badge&logo=microsoftazure&logoColor=white)](#despliegue-en-azure)

[Demo en Azure](http://158.23.21.90) · [Puesta en marcha](#puesta-en-marcha) · [Esquema de BD](#esquema-de-base-de-datos) · [Rúbrica](#funcionalidades-y-rubrica)

</div>

<details>
<summary><strong>Índice</strong></summary>

- [Sobre el proyecto](#sobre-el-proyecto)
- [Capturas de pantalla](#capturas-de-pantalla)
- [Funcionalidades y rúbrica](#funcionalidades-y-rubrica)
- [Rutas REST](#rutas-rest)
- [Arquitectura](#arquitectura)
- [Esquema de base de datos](#esquema-de-base-de-datos)
- [Stack](#stack)
- [Puesta en marcha](#puesta-en-marcha)
- [Uso](#uso)
- [Pruebas](#pruebas)
- [Decisiones de diseño](#decisiones-de-diseno)
- [Despliegue en Azure](#despliegue-en-azure)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Roadmap](#roadmap)

</details>

## Sobre el proyecto

Muchas agendas guardan números, pero no **relaciones**: no sabes si un teléfono es de tu tía, de tu trabajo o de un repartidor, ni a qué ciudad pertenece cada persona. **Circle** resuelve eso con un modelo simple y estricto:

- cada **usuario** tiene su propio espacio privado e **invisible** para los demás (aislamiento entre cuentas, requisito 4.5);
- cada **contacto** tiene nombre, apellidos y apodo;
- cada contacto cuelga **medios tipados** (teléfono móvil, teléfono fijo, correo, WhatsApp, dirección), validados según su tipo y sin duplicados;
- todo se explora en una lista A–Z con brújula alfabética, búsqueda que perdona errores tipográficos y un **mapa** con la ubicación aproximada de cada persona.

Está construido siguiendo la arquitectura por capas del curso —**Controller → Service → Repository**— con MVC REST limpio, JPA correcto (relaciones dueñas de las FK, `LAZY` + `JOIN FETCH`, transacciones en servicio) y contraseñas con **BCrypt**.

## Capturas de pantalla

**Acceso** — inicio de sesión (el registro usa la misma pantalla dividida):

<div align="center">
<img src="docs/images/login.png" alt="Inicio de sesión de Circle: Tu círculo, en un solo lugar — formulario Bienvenido con usuario y contraseña" width="860" />
</div>

**Lista de contactos con Circle Compass**

<div align="center">
<img src="docs/images/contactos.png" alt="Lista de contactos de Circle agrupada por letra, con buscador, filtros por tipo y brújula A-Z a la derecha" width="980" />
</div>

**Ficha de detalle con medios y acciones directas**

<div align="center">
<img src="docs/images/detalle.png" alt="Ficha de Alejandro Mendoza Castillo con sus medios: teléfono móvil, correo y WhatsApp, cada uno con su botón de acción" width="980" />
</div>

**Mapa interactivo** — cada contacto con dirección aparece como pin (MapLibre + OpenStreetMap, sin API keys):

<div align="center">
<img src="docs/images/mapa.png" alt="Mapa mundial de Circle con pines agrupados por ciudad sobre los contactos del usuario" width="560" />
</div>

**Mi cuenta (solo datos propios)**

<div align="center">
<img src="docs/images/mi-cuenta.png" alt="Página Mi cuenta de Circle mostrando únicamente la cuenta del usuario en sesión" width="480" />
</div>

**Móvil (375–390 px)**

<div align="center">
<img src="docs/images/contactos-movil.png" alt="Circle en móvil: cabecera minimalista con solo el logo, lista de contactos y barra inferior de navegación" width="320" />
</div>

## Funcionalidades y rubrica

Cada criterio de la rúbrica tiene una implementación concreta y, cuando aplica, una prueba que lo demuestra:

| Criterio | Qué se implementó | Dónde (evidencia) |
|---|---|---|
| **Funcionalidad (40%)** | Registro/login con **BCrypt** (hash al registrar, `matches` al entrar); CRUD completo de contactos y de medios; solo tipos de contacto **activos**; **validación del valor según su tipo** (correo, teléfono, WhatsApp, dirección, web) con mensajes en español en el formulario; **sin duplicados** exactos por contacto+tipo (también a nivel BD); `/users` muestra **solo la cuenta propia** y editar/eliminar exige ser el dueño | `LoginService`, `UserService.encode`, `ContactMethodsService.validateValueFormat/validateNoDuplicate`, `UserService.requireOwnAccount`, `database/migracion_etapa1.sql`, índice único en `create.sql` |
| **MVC / REST (20%)** | Controladores delgados (reciben → delegan → vista); lógica de negocio en `*Service`; sin capa Dao redundante ni clases `*Bs`; usuario en sesión vía `@CurrentUser` (sin repetir `session.getAttribute`); rutas REST con `/{id}`; borrado con **modal** Bootstrap + `DELETE` (adiós `/destroy`); errores centralizados con `@ControllerAdvice` (redirect + flash a la sección correcta) | `contacts/ctrl`, `contacts/service`, `security/CurrentUserResolver`, `common/exception/GlobalControllerAdvice` |
| **JPA (20%)** | Relaciones `@ManyToOne`/`@OneToMany` **dueñas de la FK** (sin `Integer` duplicados), todo `FetchType.LAZY`; `JOIN FETCH` solo en listado y detalle para evitar **N+1**; `@Transactional(readOnly)` en lecturas y `@Transactional` en escrituras; restricciones `nullable/length/unique` coherentes con la BD; índices por FK | `persistence/entity`, `persistence/repository` (queries `findWith…By…`), anotaciones en servicios |
| **Revisión (20%)** | **24 pruebas** (`mvn test`): servicios, validaciones, duplicados, hash/login, cuenta propia y un **MockMvc de aislamiento** (un usuario no ve contactos de otro); configuración por **variables de entorno** (`DB_URL/DB_USER/DB_PASSWORD`), sin secretos en el repo; este README; `.gitignore` completo | `src/test/java`, secciones [Pruebas](#pruebas) y [Puesta en marcha](#puesta-en-marcha) |
| **Extras (+20%)** | Bootstrap 5 por CDN con formularios estilizados (`form-label`, `form-control`, `btn`); **alertas** `alert alert-success/danger alert-dismissible`; navegación responsive a dos niveles —dock flotante en escritorio y barra inferior fija en móvil (cabecera móvil minimalista solo con logo, sin hamburguesa)—; confirmaciones con `modal`; diseño responsive (breakpoints 576/768/992) | `templates/fragments/layout.html`, `static/css/circle-ui.css` |

> Todo el detalle de cada fila es verificable en el código: abre la clase citada y verás exactamente la regla descrita.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Rutas REST

| Método | Ruta | Acción |
|---|---|---|
| `GET` | `/` | Inicio de sesión (o redirect a `/contacts` si ya hay sesión) |
| `POST` | `/` | Procesar login (BCrypt) |
| `GET` | `/register/new` · `POST /register` | Registro de cuenta nueva |
| `GET` | `/contacts` | Lista A–Z del usuario + buscador/compass |
| `GET` | `/contacts/map` | Mapa de contactos con dirección |
| `GET` | `/contacts/new` · `POST /contacts` | Alta de contacto |
| `GET` | `/contacts/{id}` | Detalle + medios del contacto |
| `GET` | `/contacts/{id}/edit` · `PUT /contacts/{id}` | Editar contacto |
| `DELETE` | `/contacts/{id}` | Eliminar contacto (modal de confirmación) |
| `GET` | `/contacts/{id}/methods/new` · `POST …/methods` | Agregar medio (solo tipos activos) |
| `GET` | `/contacts/{id}/methods/{mid}/edit` · `PUT …/methods/{mid}` | Editar medio |
| `DELETE` | `/contacts/{id}/methods/{mid}` | Eliminar medio |
| `GET` | `/users` | Mi cuenta (solo la propia) |
| `PUT` / `DELETE` | `/users/{id}` | Editar / eliminar **mi** cuenta |

Los formularios HTML usan `POST` + campo `_method` (`spring.mvc.hiddenmethod.filter.enabled=true`), la forma estándar de expresar `PUT`/`DELETE` desde Thymeleaf.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Arquitectura

<div align="center">
<img src="docs/images/diagrama-arquitectura.png" alt="Diagrama de arquitectura de Circle: el usuario entra por las vistas Thymeleaf, pasa el filtro de seguridad, los controladores delegan en los servicios, estos usan los repositorios JPA y terminan en PostgreSQL" width="1000" />
</div>

Capas y responsabilidades (un solo sentido de dependencia):

| Capa | Responsabilidad | Paquete |
|---|---|---|
| Presentación | Endpoints REST, DTOs de formulario con validación Bean Validation, mensajes flash | `contacts/ctrl` (+`dto`), `controlacceso/ctrl` |
| Seguridad transversal | Filtro de sesión, `@CurrentUser` + resolver, encoder BCrypt | `security` |
| Servicio | Propiedad/aislamiento (4.5), validaciones por tipo, duplicados, cuenta propia; transaccionalidad | `contacts/service`, `controlacceso/service` |
| Modelo | Objetos planos que el servicio entrega a las vistas (sin acoplarlas a JPA) | `*/model` |
| Persistencia | Entidades JPA dueñas de las FK y repositorios Spring Data | `*/persistence` |
| Errores | `@ControllerAdvice`: acceso denegado / no encontrado → redirect con mensaje a la sección correcta | `common/exception` |

**Flujo de acceso (login)** — diagrama de secuencia UML:

```mermaid
%%{init: {"theme":"base","themeVariables":{"actorBkg":"#17181C","actorBorder":"#17181C","actorTextColor":"#FFFFFF","actorLineColor":"#9CA3AF","signalColor":"#16A34A","signalTextColor":"#111827","labelBoxBkgColor":"#17181C","labelBoxBorderColor":"#17181C","labelTextColor":"#FFFFFF","noteBkgColor":"#ECFDF5","noteBorderColor":"#16A34A"}}}%%
sequenceDiagram
    autonumber
    box rgb(239, 246, 255) Presentación
        actor U as Usuario
        participant C as LoginCtrl
    end
    box rgb(255, 251, 235) Servicio
        participant S as LoginService
        participant B as BCryptPasswordEncoder
    end
    box rgb(245, 243, 255) Persistencia
        participant R as UserJpaRepository
    end
    U->>+C: POST / username + password
    C->>C: @Valid campos no vacíos
    C->>+S: login(username, password)
    S->>+R: findByUsernameIgnoreCase(username)
    R-->>-R: usuario con hash BCrypt
    S->>+B: matches(password, hash)
    B-->>-B: true / false
    alt matches = true
        S-->>C: usuario autenticado (password = null)
        C-->>-U: sesión + redirect /contacts
    else matches = false
        S-->>C: Optional.empty
        C-->>-U: index + "Usuario o contraseña incorrectos."
    end
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Esquema de base de datos

Cuatro tablas, llaves foráneas con `ON DELETE CASCADE` del padre hacia los medios, secuencias para los IDs y `spring.jpa.hibernate.ddl-auto=none` (el esquema lo manda SQL, no Hibernate):

```mermaid
erDiagram
    USUARIO ||--o{ CONTACTO : "tiene"
    CONTACTO ||--o{ MEDIO_CONTACTO : "tiene"
    TIPO_CONTACTO ||--o{ MEDIO_CONTACTO : "clasifica"
    USUARIO {
        int id_usuario PK
        string tx_nombre
        string tx_primer_apellido
        string tx_segundo_apellido
        string tx_username UK
        string tx_password "BCrypt (60)"
    }
    CONTACTO {
        int id_contacto PK
        int fk_id_usuario FK
        string tx_nombre
        string tx_primer_apellido
        string tx_segundo_apellido
        string tx_apodo
    }
    MEDIO_CONTACTO {
        int id_medio_contacto PK
        int fk_id_contacto FK
        int fk_id_tipo FK
        string tx_valor
    }
    TIPO_CONTACTO {
        int id_tipo PK
        string tx_nombre
        string tx_descripcion
        bool st_activo
    }
```

| Tabla | Columnas (tipo · reglas) | Llaves e índices |
|---|---|---|
| `tag01_usuario` | `id_usuario` serial PK · `tx_nombre` varchar(100) NN · `tx_primer_apellido` varchar(100) NN · `tx_segundo_apellido` varchar(100) · `tx_username` varchar(50) NN **UK** · `tx_password` varchar(256) NN (hash BCrypt) | PK; `UNIQUE(tx_username)` |
| `tag02_contacto` | `id_contacto` serial PK · `fk_id_usuario` int NN · `tx_nombre`/`tx_primer_apellido` varchar(100) NN · `tx_segundo_apellido` varchar(100) · `tx_apodo` varchar(20) NN | PK; FK → `tag01_usuario` `ON DELETE CASCADE`; `idx_tag02_fk_id_usuario` |
| `tag03_medio_contacto` | `id_medio_contacto` serial PK · `fk_id_contacto` int NN · `fk_id_tipo` int NN · `tx_valor` varchar(255) NN | PK; FK → `tag02_contacto` CASCADE; FK → `cag01_tipo_contacto` (sin cascade); `idx_tag03_fk_id_contacto`, `idx_tag03_fk_id_tipo`; **único** `(fk_id_contacto, fk_id_tipo, lower(tx_valor))` |
| `cag01_tipo_contacto` | `id_tipo` serial PK · `tx_nombre` varchar(100) NN · `tx_descripcion` varchar(255) NN · `st_activo` bool NN | PK; catálogo: 5 tipos activos + Fax inactivo en seed |

Scripts en `database/`:

| Archivo | Para qué |
|---|---|
| `build.sql` | BD nueva desde cero: crea `agenda-web`, extensión `unaccent`, aplica `create.sql` + `seed.sql` |
| `create.sql` | Esquema completo (tablas, FKs, índices, unicidad) |
| `seed.sql` | Catálogo, 2 usuarios con hashes BCrypt, **128 contactos** (123 de `hermes` + 5 de `usuario2`) y **414 medios** |
| `migracion_etapa1.sql` | Bases anteriores: convierte contraseñas en texto plano a BCrypt (`pgcrypto`). Idempotente |
| `migracion_etapa4.sql` | Bases anteriores: índices + índice único de duplicados. Idempotente |
| `restaurar_hermes_ejemplo.sql` | Repone solo el ejemplo de `hermes` si faltara (ids 1–123 / 1–395) en una BD ya creada |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Stack

| Tecnología | Versión | Para qué |
|---|---|---|
| Java | 21 | Lenguaje y runtime |
| Spring Boot | 3.2.5 | MVC, JPA, validación, Thymeleaf |
| Spring Data JPA / Hibernate | (Boot 3.2.5) | Persistencia; `ddl-auto=none`, `open-in-view=false` |
| Spring Security Crypto | 6.2.4 (Boot) | Solo `BCryptPasswordEncoder` (sin el framework completo de seguridad) |
| PostgreSQL | 16 | Base de datos |
| Thymeleaf | 3.1 | Vistas server-side |
| Bootstrap | 5.3.3 (CDN) | UI: navbar, alertas, modales, formularios, grid responsive |
| Lombok | 1.18.36 | Constructores, builders, getters/setters |
| MapLibre GL + OpenStreetMap | 4.7.1 (CDN) | Mapa interactivo sin API keys |
| Maven | 3.9+ | Build (`target/circle-agenda.jar`) |
| JUnit 5 + Mockito + MockMvc | (Boot test) | 24 pruebas |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Puesta en marcha

### Prerrequisitos

* Java 21, Maven 3.9+, PostgreSQL 16

### 1. Crear la base de datos

```bash
cd database
psql -U postgres -d postgres -f build.sql
```

### 2. Cuentas de prueba del seed

| Usuario | Contraseña | Contactos precargados |
|---|---|---|
| `hermes` | `prueba123` | 123 contactos (A–Z, 39 regiones) |
| `usuario2` | `prueba123` | 5 contactos aislados (útil para demostrar el requisito 4.5) |

### 3. Compilar y ejecutar

```bash
mvn clean package -DskipTests
java -jar target/circle-agenda.jar
```

Disponible en **`http://localhost:8080`**. La conexión se lee de variables de entorno (en `application.properties` solo quedan defaults de desarrollo local):

| Variable | Uso |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/agenda-web` |
| `DB_USER` / `DB_PASSWORD` | Credenciales (en Azure viven en `/etc/agenda.env`, fuera del repo) |

### 4. Si tu BD ya existía (antes de las mejoras)

```bash
psql -d agenda-web -f database/migracion_etapa1.sql   # hashes BCrypt
psql -d agenda-web -f database/migracion_etapa4.sql   # índices + unicidad
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Uso

1. **Entrar / registrarse** — `/` para entrar, *Crear cuenta* para `/register/new`. El `username` debe ser único (`UserService.usernameExistsForOtherUser`).
2. **Contactos** — en `/contacts` usas el buscador (perdona errores tipográficos: distancia de Levenshtein en `static/js/math/Algoritmos.js`), los filtros por tipo y la **brújula A–Z** de la derecha para saltar entre letras. *+ Nuevo* crea contactos; el detalle (`/contacts/{id}`) concentra todo.
3. **Medios** — *Agregar medio* elige solo tipos activos. El valor se valida según el tipo, por ejemplo: correo `nombre@dominio.com`; teléfono/WhatsApp con 7–15 dígitos (se ignoran espacios, guiones y `+`); dirección ≥ 5 caracteres. Duplicar el mismo valor con el mismo tipo en el mismo contacto se rechaza con mensaje en el formulario (y también lo bloquea el índice único de BD).
4. **Acciones directas** — en la ficha, cada medio ofrece Llamar (`tel:`), Correo (`mailto:`) o WhatsApp (`wa.me`) sin integraciones pagadas.
5. **Mapa** — `/contacts/map` geocodifica las direcciones (OpenStreetMap Nominatim) y agrupa pines por ciudad.
6. **Mi cuenta** — `/users` muestra solo tu cuenta; puedes editarla o eliminarla (con modal). Nadie más aparece en esa pantalla.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Pruebas

```bash
mvn test
```

Salida esperada: **`Tests run: 24, Failures: 0, Errors: 0` — BUILD SUCCESS**.

| Clase | Qué demuestra |
|---|---|
| `ContactsServiceTest` (5) | Alta con dueño asignado y trim; contacto ajeno = no encontrado; borrar ajeno no borra nada |
| `ContactMethodsServiceTest` (10) | Correo/teléfono válidos e inválidos por tipo, tipo inactivo rechazado, duplicado mismo tipo rechazado, mismo valor con otro tipo permitido, editarse a sí mismo no cuenta como duplicado, medio ajeno bloqueado |
| `LoginServiceTest` (4) | El hash BCrypt ≠ texto plano; login correcto / incorrecto / usuario inexistente |
| `UserServiceTest` (3) | Solo cuenta propia; **regresión**: editar el nombre no toca la colección de contactos |
| `ContactsCtrlMockMvcTest` (2) | Aislamiento **4.5** a nivel web: con sesión de `usuario2`, ver un contacto de `hermes` redirige con error; ver el propio responde 200 |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Decisiones de diseno

- **Controller → Service → Repository, sin Dao ni `*Bs`.** El Dao anterior solo envolvía a los `JpaRepository`; la capa `Bs` además concentraba reconstrucciones de entidades que causaban pérdidas de datos (abajo). Los controladores quedaron delgados y las reglas viven en los servicios.
- **Sesión sin repetir código.** `@CurrentUser User` resuelto por `CurrentUserResolver` (`HandlerMethodArgumentResolver`) en vez de `session.getAttribute("usuarioSesion")` en cada método.
- **URLs `/contacts/{id}`, sin slug ofuscado.** La convención REST del curso pide rutas por id; la protección real no es ocultar el número, sino **filtrar por dueño en cada consulta** (`findWithMethodsByIdAndUserId`, `findWithTypeByIdAndContactUserId`): lo ajeno simplemente no se encuentra.
- **Validación por nombre del tipo, no por id.** El tipo se resuelve desde el catálogo (`cag01`) y se valida por su nombre (“Correo electrónico”, “WhatsApp”…). Si el seed reordena ids, la validación no se rompe.
- **Duplicado = contacto + tipo + valor.** El mismo número puede ser Teléfono móvil **y** WhatsApp (así viene en el seed), pero no dos veces como el mismo tipo. La regla existe en el servicio *y* en un índice único con `lower(tx_valor)` (no distingue mayúsculas).
- **JPA sin sorpresas.** Relaciones dueñas de la FK (fuera los `Integer` duplicados), todo `LAZY`, y `JOIN FETCH` únicamente donde la vista necesita la colección (listado/detalle/mapa): con `open-in-view=false` el mapeo ocurre dentro de la transacción del servicio y no hay N+1 ni `LazyInitializationException`.
- **Modelo plano + DTO solo para formularios.** `model/` desacopla las vistas de JPA; los `ctrl/dto/` existen solo para recibir formularios validados (`@Valid` + `BindingResult` + `th:errors`).
- **Cookie de sesión.** `http-only` + `same-site=lax` siempre; `secure=true` queda preparado (comentado) y se activa vía `SERVER_SERVLET_SESSION_COOKIE_SECURE=true` cuando exista HTTPS.
- **Lección aprendida (bug real encontrado en producción).** Editar el nombre de un usuario borró todos sus contactos: la capa vieja reconstruía la entidad desde el modelo **sin** su colección y, al hacer `merge` con `orphanRemoval`, JPA borraba los “huérfanos” en cascada. Hoy se muta la entidad **administrada** (usuario y contacto), hay prueba de regresión y el ejemplo de `hermes` quedó restaurado en Azure con `restaurar_hermes_ejemplo.sql`.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Despliegue en Azure

La versión pública corre en una VM **Ubuntu 24.04 · Standard_B2ats_v2 (1 GiB RAM, swap 2 GB) · Mexico Central**, con OpenJDK 21, PostgreSQL y nginx (proxy inverso `/` → `127.0.0.1:8080`, puerto 8080 no expuesto). El servicio `systemd` **agenda** ejecuta el jar con variables `DB_*` desde un archivo de entorno fuera del repositorio.

**Redespliegue tras cada mejora:**

```bash
# en tu Mac (con pruebas en verde)
mvn -q clean package
scp -i <tu-llave.pem> target/circle-agenda.jar azureuser@<ip>:~/
# solo si cambió la BD: copiar database/ y aplicar la migración que toque

# en la VM
sudo systemctl restart agenda
sudo systemctl status agenda --no-pager | grep Active
curl -sI http://localhost:8080/
```

Verificación mínima de entrega: la agenda abre en la URL pública, el login funciona con las cuentas de prueba y el CRUD completo responde.

**Pendiente consciente (fuera del código, de infraestructura):** etiqueta DNS o dominio propio (`server_name` + `certbot --nginx -d <dominio>`), activar `cookie.secure=true` con HTTPS, respaldo diario con `pg_dump` hacia `/var/backups` + snapshot del disco, alerta de presupuesto en Cost Management y mantener al día la IP permitida en la regla SSH del NSG.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Estructura del repositorio

```text
circle/
├── pom.xml
├── README.md
├── database/                  # build, create, seed, migraciones y restauración
├── docs/
│   ├── guia-migracion-spring-boot.md
│   └── images/                # screenshots de este README (login, registro, lista…)
└── src/
    ├── main/java/mx/ipn/upiicsa/web/
    │   ├── App.java
    │   ├── security/          # filtro de sesión, @CurrentUser, BCrypt
    │   ├── common/exception/  # @ControllerAdvice global
    │   ├── controlacceso/     # Usuarios: ctrl · service · model · persistence
    │   └── contacts/          # Contactos y medios: ctrl · service · model · persistence
    └── main/resources/
        ├── application.properties
        ├── templates/         # Thymeleaf (contacts, methods, users, register…)
        └── static/            # CSS (Circle UI), JS modular, img (logo)
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Roadmap

- [x] MVC limpio: Controller → Service → Repository, sin Dao ni `Bs`
- [x] BCrypt + migración de contraseñas existentes
- [x] Validaciones por tipo y control de duplicados (servicio + BD)
- [x] REST por id, DELETE con modal, `@ControllerAdvice`
- [x] JPA: relaciones dueñas, `LAZY` + `JOIN FETCH`, sin N+1
- [x] 24 pruebas (servicio, login, cuenta propia, MockMvc 4.5)
- [x] Despliegue en Azure (VM + systemd + nginx)
- [ ] Dominio propio / etiqueta DNS + HTTPS (certbot) y cookie `secure`
- [ ] Respaldo diario `pg_dump` y alerta de presupuesto

---

<div align="center">

Proyecto final · **Programación Web 5CM52** · UPIICSA-IPN

<a href="#readme-top">↑ back to top</a>

</div>

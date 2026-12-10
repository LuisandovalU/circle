# Guía de migración a Spring Boot + JPA + Lombok + Thymeleaf

Esta guía muestra cómo trasladar directamente las 4 entidades, las vistas HTML/CSS/JS y las reglas de negocio de este proyecto al proyecto base de **Spring Boot** que proporcione el docente (paquete `mx.ipn.upiicsa.web`).

---

## 1. Equivalencia de arquitectura MVC

| Capa en este proyecto (HTML/CSS/JS) | Capa equivalente en Spring Boot |
|---|---|
| `js/model/entity/Entities.js` | `mx.ipn.upiicsa.web.model.entity.*` (`@Entity`, `@Table`, Lombok) |
| `js/model/persistence/AgendaDatabase.js` | `mx.ipn.upiicsa.web.repository.*` (`JpaRepository`) |
| `js/model/bs/AuthService.js` y `AgendaService.js` | `mx.ipn.upiicsa.web.service.*` (`@Service`, `@Transactional`) |
| `js/filters/AuthFilter.js` | `HandlerInterceptor` / `OncePerRequestFilter` / Spring Security |
| `js/controller/*.js` | `mx.ipn.upiicsa.web.controller.*` (`@Controller`) |
| `*.html` | `src/main/resources/templates/*.html` (Thymeleaf) |
| `css/*.css` y `js/utils/FormValidator.js` | `src/main/resources/static/css/` y `static/js/` |

---

## 2. Entidades JPA + Lombok alineadas a `database/create.sql`

```java
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tag01_usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "tx_primer_apellido", length = 100, nullable = false)
    private String primerApellido;

    @Column(name = "tx_segundo_apellido", length = 100)
    private String segundoApellido;

    @Column(name = "tx_username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "tx_password", length = 256, nullable = false)
    private String password;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Contacto> contactos = new ArrayList<>();
}
```

```java
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tag02_contacto")
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contacto")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "tx_primer_apellido", length = 100, nullable = false)
    private String primerApellido;

    @Column(name = "tx_segundo_apellido", length = 100)
    private String segundoApellido;

    @Column(name = "tx_apodo", length = 20, nullable = false)
    private String apodo;

    @OneToMany(mappedBy = "contacto", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MedioContacto> medios = new ArrayList<>();
}
```

```java
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "cag01_tipo_contacto")
public class TipoContacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo")
    private Integer id;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "tx_descripcion", length = 255, nullable = false)
    private String descripcion;

    @Column(name = "st_activo", nullable = false)
    private Boolean activo;
}
```

```java
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tag03_medio_contacto")
public class MedioContacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medio_contacto")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_id_contacto", nullable = false)
    private Contacto contacto;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fk_id_tipo", nullable = false)
    private TipoContacto tipo;

    @Column(name = "tx_valor", length = 255, nullable = false)
    private String valor;
}
```

---

## 3. Repositorios Spring Data JPA (con control de propiedad por usuario)

```java
public interface ContactoRepository extends JpaRepository<Contacto, Integer> {
    List<Contacto> findByUsuarioIdOrderByNombreAsc(Integer idUsuario);
    Optional<Contacto> findByIdAndUsuarioId(Integer idContacto, Integer idUsuario);
}

public interface MedioContactoRepository extends JpaRepository<MedioContacto, Integer> {
    List<MedioContacto> findByContactoId(Integer idContacto);
    Optional<MedioContacto> findByIdAndContactoUsuarioId(Integer idMedio, Integer idUsuario);
}

public interface TipoContactoRepository extends JpaRepository<TipoContacto, Integer> {
    List<TipoContacto> findByActivoTrueOrderByNombreAsc();
}
```

---

## 4. Rutas MVC sugeridas (convención RESTful para la rúbrica)

| Vista actual | Ruta Spring MVC | Método HTTP | Acción |
|---|---|---|---|
| `contactos.html` | `/contactos` | `GET` | Listar contactos del usuario en sesión |
| `contacto-form.html` | `/contactos/nuevo` | `GET` | Mostrar formulario de alta |
| `contacto-form.html` | `/contactos` | `POST` | Guardar nuevo contacto (`@ModelAttribute`) |
| `contacto-detalle.html` | `/contactos/{id}` | `GET` | Ver ficha de contacto y sus medios |
| `contacto-form.html` | `/contactos/{id}/editar` | `GET` | Mostrar formulario con datos precargados |
| `contacto-form.html` | `/contactos/{id}` | `POST` | Actualizar contacto |
| Modal en lista/detalle | `/contactos/{id}/eliminar` | `POST` | Eliminar contacto propio |
| `medio-form.html` | `/contactos/{id}/medios/nuevo` | `GET` | Mostrar formulario con `tiposActivos` |
| `medio-form.html` | `/contactos/{id}/medios` | `POST` | Agregar medio de contacto |
| `medio-form.html` | `/medios/{id}/editar` | `GET` | Editar medio de contacto |
| `medio-form.html` | `/medios/{id}` | `POST` | Actualizar medio de contacto |
| Modal en detalle | `/medios/{id}/eliminar` | `POST` | Eliminar medio de contacto |

---

## 5. Adaptación directa de las vistas HTML a Thymeleaf

Las hojas `css/theme.css`, `css/forms.css`, `css/tables.css` y `js/utils/FormValidator.js` se copian tal cual a `src/main/resources/static/`. En las plantillas HTML solo se sustituye el renderizado JS por atributos Thymeleaf:

- **Tabla de contactos (`contactos.html`):**
  ```html
  <tr th:each="contacto, stat : ${contactos}" th:classappend="${stat.odd} ? 'odd' : ''">
    <td th:text="${contacto.nombre + ' ' + contacto.primerApellido}"></td>
    <td><span class="badge-apodo" th:text="${contacto.apodo}"></span></td>
  </tr>
  ```
- **Formulario de contacto (`contacto-form.html`):**
  ```html
  <form th:action="${contacto.id == null} ? @{/contactos} : @{/contactos/{id}(id=${contacto.id})}"
        th:object="${contacto}" method="post">
    <input type="text" th:field="*{nombre}" class="form-control" maxlength="100" />
    <input type="text" th:field="*{primerApellido}" class="form-control" maxlength="100" />
    <input type="text" th:field="*{segundoApellido}" class="form-control" maxlength="100" />
    <input type="text" th:field="*{apodo}" class="form-control" maxlength="20" />
  </form>
  ```
- **Select de tipos activos (`medio-form.html`):**
  ```html
  <select th:field="*{tipo.id}" class="form-select">
    <option value="-1">Seleccione un tipo de contacto activo</option>
    <option th:each="tipo : ${tiposActivos}"
            th:value="${tipo.id}"
            th:text="${tipo.nombre}">
    </option>
  </select>
  ```
- **Alertas Bootstrap (equivalentes a `UiHelper.setFlash`):**
  Usar `RedirectAttributes.addFlashAttribute("successMessage", "...")` en el `@Controller` y mostrarlo con `th:if="${successMessage}"`.

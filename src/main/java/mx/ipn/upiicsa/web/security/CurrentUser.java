package mx.ipn.upiicsa.web.security;

import java.lang.annotation.*;

/**
 * Marca un parámetro para que Spring inyecte al usuario de la sesión.
 *
 * <p>Uso: {@code @CurrentUser User usuario}. Sustituye al repetido
 * {@code session.getAttribute} en cada controlador: el valor lo resuelve
 * {@code CurrentUserResolver} y, si no hay sesión, llega {@code null} para
 * que el filtro ya haya redirigido antes.
 * Rúbrica: §5 (MVC limpio) y §8 MVC/REST.</p>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {}
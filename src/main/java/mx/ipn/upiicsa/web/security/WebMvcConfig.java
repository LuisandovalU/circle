package mx.ipn.upiicsa.web.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuración MVC que registra el resolver de {@code @CurrentUser}.
 *
 * <p>Sin este registro, Spring no sabría cómo resolver los parámetros
 * marcados con {@code @CurrentUser} en los controladores.
 * Rúbrica: §5 (Spring Boot / MVC).</p>
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    private final CurrentUserResolver resolver;
    @Override public void addArgumentResolvers(List<HandlerMethodArgumentResolver> r) { r.add(resolver); }
}
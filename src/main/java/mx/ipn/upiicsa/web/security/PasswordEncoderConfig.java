package mx.ipn.upiicsa.web.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Bean del codificador de contraseñas: BCrypt.
 *
 * <p>Se registra un único {@code PasswordEncoder} (implementación BCrypt de
 * spring-security-crypto, sin el framework completo de Spring Security) y
 * lo consumen registro y login: al guardar se codifica, al entrar se
 * compara con {@code matches} contra el hash.
 * Rúbrica: §4.5 y §8 Funcionalidad (contraseñas protegidas).</p>
 */
@Configuration
public class PasswordEncoderConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
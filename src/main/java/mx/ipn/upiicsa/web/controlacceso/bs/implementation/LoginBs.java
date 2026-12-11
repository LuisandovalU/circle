package mx.ipn.upiicsa.web.controlacceso.bs.implementation;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
@RequiredArgsConstructor
public class LoginBs {
    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        return userJpaRepository.findByUsernameIgnoreCase(username.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(UserJpa::toEntity);
    }
}

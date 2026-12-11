package mx.ipn.upiicsa.web.controlacceso.service;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginService {
    private final UserJpaRepository repository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> login(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        return repository.findByUsernameIgnoreCase(username.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(UserJpa::toEntity);
    }
}
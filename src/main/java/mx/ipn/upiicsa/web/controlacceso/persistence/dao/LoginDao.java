package mx.ipn.upiicsa.web.controlacceso.persistence.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class LoginDao {
    private final UserJpaRepository userJpaRepository;

    public Optional<User> login(String username, String password) {
        return userJpaRepository.findByUsernameAndPassword(username, password)
                .map(UserJpa::toEntity);
    }
}

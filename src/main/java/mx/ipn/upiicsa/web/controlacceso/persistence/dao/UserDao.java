package mx.ipn.upiicsa.web.controlacceso.persistence.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class UserDao {
    private final UserJpaRepository userJpaRepository;

    public User save(User user) {
        var saved = userJpaRepository.save(UserJpa.fromEntity(user));
        return saved.toEntity();
    }

    public List<User> findAll() {
        return userJpaRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(UserJpa::toEntity)
                .toList();
    }

    public Optional<User> findById(Integer idUsuario) {
        return userJpaRepository.findById(idUsuario).map(UserJpa::toEntity);
    }

    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsernameIgnoreCase(username);
    }

    public boolean existsByUsernameExcludingId(String username, Integer id) {
        return userJpaRepository.existsByUsernameIgnoreCaseAndIdNot(username, id);
    }

    public void deleteById(Integer idUsuario) {
        userJpaRepository.deleteById(idUsuario);
    }
}

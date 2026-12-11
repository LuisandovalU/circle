package mx.ipn.upiicsa.web.controlacceso.bs.implementation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.dao.UserDao;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
@RequiredArgsConstructor
public class UserBs {
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public boolean usernameExists(String username) {
        return username != null && userDao.existsByUsername(username.trim());
    }

    public boolean usernameExistsForOtherUser(String username, Integer userId) {
        return username != null && userDao.existsByUsernameExcludingId(username.trim(), userId);
    }

    @Transactional(rollbackOn = Exception.class)
    public User create(User user) {
        user.setName(user.getName().trim());
        user.setLastName(user.getLastName().trim());
        user.setSecondLastName(
                user.getSecondLastName() != null && !user.getSecondLastName().isBlank()
                        ? user.getSecondLastName().trim()
                        : null
        );
        user.setUsername(user.getUsername().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userDao.save(user);
    }

    public List<User> findAll() {
        return userDao.findAll();
    }

    public Optional<User> findById(Integer idUsuario) {
        return userDao.findById(idUsuario);
    }

    @Transactional(rollbackOn = Exception.class)
    public Optional<User> update(User user) {
        var userResult = userDao.findById(user.getId());
        if (userResult.isPresent()) {
            var userSaved = userResult.get();
            userSaved.setName(user.getName().trim());
            userSaved.setLastName(user.getLastName().trim());
            userSaved.setSecondLastName(
                    user.getSecondLastName() != null && !user.getSecondLastName().isBlank()
                            ? user.getSecondLastName().trim()
                            : null
            );
            userSaved.setUsername(user.getUsername().trim());
            return Optional.of(userDao.save(userSaved));
        }
        return Optional.empty();
    }

    @Transactional(rollbackOn = Exception.class)
    public boolean delete(Integer idUsuario) {
        if (userDao.findById(idUsuario).isPresent()) {
            userDao.deleteById(idUsuario);
            return true;
        }
        return false;
    }
}

package mx.ipn.upiicsa.web.controlacceso.bs.implementation;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.dao.LoginDao;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
@RequiredArgsConstructor
public class LoginBs {
    private final LoginDao loginDao;

    public Optional<User> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        return loginDao.login(username.trim(), password);
    }
}

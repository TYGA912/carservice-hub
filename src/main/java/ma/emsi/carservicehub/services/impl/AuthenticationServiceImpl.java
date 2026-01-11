package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.UserDao;
import ma.emsi.carservicehub.dao.csv.UserCsvDao;
import ma.emsi.carservicehub.models.User;
import ma.emsi.carservicehub.services.AuthenticationService;
import ma.emsi.carservicehub.utils.SessionManager;

import java.util.List;

public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserDao userDao = new UserCsvDao();

    @Override
    public User authenticate(String username, String password) {
        List<User> users = userDao.chargerUsers();
        return users.stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void logout() {
        SessionManager.getInstance().clearSession();
    }

    @Override
    public User getCurrentUser() {
        return SessionManager.getInstance().getCurrentUser();
    }
}

package ru.edu.coworking.server.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.exception.EntityNotFoundException;
import ru.edu.coworking.common.service.UserService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Component
class BrowserSession {

    private static final String USER_ID = BrowserSession.class.getName() + ".userId";
    private final UserService users;

    BrowserSession(UserService users) {
        this.users = users;
    }

    UserDto signIn(HttpServletRequest request, String username, String password) {
        UserDto user = users.login(username, password);
        signOut(request);
        request.getSession().setAttribute(USER_ID, user.getId());
        return user;
    }

    void signOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    UserDto requireUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Long id = session == null ? null : (Long) session.getAttribute(USER_ID);
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Войдите в систему");
        }
        try {
            UserDto user = users.getById(id);
            if (!user.isBlocked()) {
                return user;
            }
        } catch (EntityNotFoundException ignored) {
            // The account may have been deleted in the desktop client.
        }
        signOut(request);
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Учётная запись недоступна");
    }
}

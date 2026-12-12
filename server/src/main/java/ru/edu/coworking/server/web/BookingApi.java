package ru.edu.coworking.server.web;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.edu.coworking.common.dto.BookingDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.enums.BookingStatus;
import ru.edu.coworking.common.enums.Role;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.BookingService;
import ru.edu.coworking.common.service.TariffService;
import ru.edu.coworking.common.service.UserService;
import ru.edu.coworking.common.service.WorkspaceService;
import ru.edu.coworking.server.entity.BookingEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.BookingRepository;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
class BookingApi {

    // A cross-origin HTML form cannot set this header; the API does not enable CORS.
    private static final String BROWSER_WRITE = "X-Coworking-Request=web";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final BrowserSession sessions;
    private final UserService users;
    private final BookingService bookings;
    private final BookingRepository bookingRepository;
    private final WorkspaceService workspaces;
    private final TariffService tariffs;

    BookingApi(BrowserSession sessions, UserService users, BookingService bookings,
               WorkspaceService workspaces, TariffService tariffs, BookingRepository bookingRepository) {
        this.sessions = sessions;
        this.users = users;
        this.bookings = bookings;
        this.bookingRepository = bookingRepository;
        this.workspaces = workspaces;
        this.tariffs = tariffs;
    }

    @GetMapping("/session")
    Map<String, Object> session(HttpServletRequest request) {
        return userData(sessions.requireUser(request));
    }

    @PostMapping(path = "/session", headers = BROWSER_WRITE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String, Object> signIn(@RequestBody Credentials input, HttpServletRequest request) {
        validateCredentials(input);
        return userData(sessions.signIn(request, input.username.trim(), input.password));
    }

    @PostMapping(path = "/registration", headers = BROWSER_WRITE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    void register(@RequestBody Registration input) {
        validateCredentials(input);
        UserDto user = new UserDto();
        user.setUsername(input.username);
        user.setPassword(input.password);
        user.setFullName(input.fullName);
        users.register(user);
    }

    @DeleteMapping(path = "/session", headers = BROWSER_WRITE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void signOut(HttpServletRequest request) {
        sessions.signOut(request);
    }

    @GetMapping("/booking-options")
    Map<String, Object> options(HttpServletRequest request) {
        UserDto actor = sessions.requireUser(request);
        List<UserDto> selectableUsers = isAdmin(actor) ? users.getAll() : Collections.singletonList(actor);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("users", selectableUsers.stream().map(BookingApi::userData).collect(Collectors.toList()));
        response.put("workspaces", workspaces.getAll());
        response.put("tariffs", tariffs.getAll());
        response.put("statuses", BookingStatus.values());
        response.put("now", DATE.format(LocalDateTime.now().withSecond(0).withNano(0)));
        return response;
    }

    @GetMapping("/bookings")
    List<Map<String, Object>> list(HttpServletRequest request) {
        UserDto actor = sessions.requireUser(request);
        List<BookingDto> rows = isAdmin(actor) ? bookings.getAll() : bookings.getByUser(actor.getId());
        return rows.stream().map(BookingApi::bookingData).collect(Collectors.toList());
    }

    @GetMapping("/bookings/{id}")
    Map<String, Object> get(@PathVariable("id") Long id, HttpServletRequest request) {
        return bookingData(visibleBooking(id, sessions.requireUser(request)));
    }

    @PostMapping(path = "/bookings", headers = BROWSER_WRITE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@RequestBody BookingInput input, HttpServletRequest request) {
        return bookingData(bookings.create(toBooking(null, input, sessions.requireUser(request))));
    }

    @Transactional
    @PutMapping(path = "/bookings/{id}", headers = BROWSER_WRITE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> update(@PathVariable("id") Long id, @RequestBody BookingInput input,
                               HttpServletRequest request) {
        UserDto actor = sessions.requireUser(request);
        checkBeforeWrite(id, actor);
        return bookingData(bookings.update(toBooking(id, input, actor)));
    }

    @Transactional
    @DeleteMapping(path = "/bookings/{id}", headers = BROWSER_WRITE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, HttpServletRequest request) {
        checkBeforeWrite(id, sessions.requireUser(request));
        bookings.delete(id);
    }

    private BookingDto visibleBooking(Long id, UserDto actor) {
        BookingDto booking = bookings.getById(id);
        requireOwnerOrAdmin(actor, booking.getUserId());
        return booking;
    }

    private void checkBeforeWrite(Long id, UserDto actor) {
        BookingEntity booking = bookingRepository.findForUpdate(id).orElseThrow(BookingApi::missingBooking);
        requireOwnerOrAdmin(actor, booking.getUser().getId());
    }

    private static void requireOwnerOrAdmin(UserDto actor, Long ownerId) {
        if (!isAdmin(actor) && !actor.getId().equals(ownerId)) {
            throw missingBooking();
        }
    }

    private static ResponseStatusException missingBooking() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Бронирование не найдено");
    }

    private static BookingDto toBooking(Long id, BookingInput input, UserDto actor) {
        if (input.hours == null || !input.hours.isIntegralNumber() || !input.hours.canConvertToInt()) {
            throw new ValidationException("Количество часов должно быть целым числом");
        }
        BookingDto dto = new BookingDto();
        dto.setId(id);
        dto.setUserId(isAdmin(actor) ? input.userId : actor.getId());
        dto.setWorkspaceId(input.workspaceId);
        dto.setTariffId(input.tariffId);
        dto.setHours(input.hours.intValue());
        dto.setStatus(input.status);
        if (input.startTime != null && !input.startTime.isEmpty()) {
            try {
                LocalDateTime start = LocalDateTime.parse(input.startTime, DATE);
                ZoneId zone = ZoneId.systemDefault();
                if (zone.getRules().getValidOffsets(start).isEmpty()) {
                    throw new ValidationException("Указанное время не существует в часовом поясе сервера");
                }
                dto.setStartTime(Date.from(start.atZone(zone).toInstant()));
            } catch (DateTimeParseException ex) {
                throw new ValidationException("Введите корректные дату и время начала");
            }
        }
        return dto;
    }

    private static boolean isAdmin(UserDto user) {
        return user.getRole() == Role.ADMIN;
    }

    private static void validateCredentials(Credentials input) {
        if (input.username == null || input.username.trim().isEmpty()
                || input.password == null || input.password.isEmpty()) {
            throw new ValidationException("Введите логин и пароль");
        }
    }

    private static Map<String, Object> userData(UserDto user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("fullName", user.getFullName());
        result.put("role", user.getRole());
        return result;
    }

    private static Map<String, Object> bookingData(BookingDto booking) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", booking.getId());
        result.put("userId", booking.getUserId());
        result.put("userName", booking.getUserName());
        result.put("workspaceId", booking.getWorkspaceId());
        result.put("workspaceName", booking.getWorkspaceName());
        result.put("tariffId", booking.getTariffId());
        result.put("tariffName", booking.getTariffName());
        result.put("startTime", booking.getStartTime() == null ? null : DATE.format(DtoMapper.toLocalDateTime(booking.getStartTime())));
        result.put("hours", booking.getHours());
        result.put("status", booking.getStatus());
        return result;
    }

    static class Credentials {
        public String username;
        public String password;
    }

    static class Registration extends Credentials {
        public String fullName;
    }

    static class BookingInput {
        public Long userId;
        public Long workspaceId;
        public Long tariffId;
        public String startTime;
        public JsonNode hours;
        public BookingStatus status;
    }
}

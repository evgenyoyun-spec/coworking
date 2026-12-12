package ru.edu.coworking.server.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class BookingPage {

    @GetMapping({"/bookings", "/bookings/"})
    String bookings() {
        return "forward:/bookings/index.html";
    }
}

package com.movie.reservation.controller;

import com.movie.reservation.model.*;
import com.movie.reservation.repo.*;
import com.movie.reservation.service.BookingService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(originPatterns = {
    "http://localhost:5173",
    "https://screenx-movie-booking-app.vercel.app",
    "https://screenx-movie-booking-*-sanjaykandimalla19.vercel.app"
})
public class ApiController {

    private final MovieRepository movies;
    private final SeatRepository seats;
    private final BookingRepository bookings;
    private final BookingService service;

    public ApiController(
            MovieRepository m,
            SeatRepository s,
            BookingRepository b,
            BookingService service) {
        movies = m;
        seats = s;
        bookings = b;
        this.service = service;
    }

    @GetMapping("/movies")
    public List<Movie> movies() {
        return movies.findAll();
    }

    @GetMapping("/movies/{id}/seats")
    public List<Map<String, Object>> seatList(@PathVariable Long id) {

        if (!movies.existsById(id)) {
            throw new IllegalArgumentException("Movie not found");
        }

        return seats.findByMovieIdOrderBySeatNumber(id)
                .stream()
                .sorted(Comparator.comparingInt(s -> seatOrder(s.seatNumber)))
                .map(s -> {
                    Map<String, Object> x = new LinkedHashMap<>();
                    x.put("seatNumber", s.seatNumber);
                    x.put("status", s.booked ? "BOOKED" : "AVAILABLE");
                    return x;
                })
                .toList();
    }

    private int seatOrder(String value) {
        return (value.charAt(0) - 'A') * 100
                + Integer.parseInt(value.substring(1));
    }

    public record BookingRequest(
            Long movieId,
            String userName,
            List<String> seats) {
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> reserve(
            @RequestBody BookingRequest r,
            @RequestHeader(value = "Idempotency-Key", required = false) String key) {

        if (r == null) {
            throw new IllegalArgumentException("Booking request body is required");
        }

        Booking b = service.reserve(
                r.movieId(),
                r.userName(),
                r.seats(),
                key
        );

        Map<String, Object> out = new LinkedHashMap<>();

        out.put("bookingId", b.id);
        out.put("user", b.user.name);
        out.put("userId", b.user.id);
        out.put("movie", b.movie.title);
        out.put("seats", b.seatNumbers);
        out.put("totalAmount", b.totalAmount);
        out.put("discount",
                b.seatNumbers.size() >= 4
                        ? b.seatNumbers.size() * 150 * 0.15
                        : 0);
        out.put("status", b.status);
        out.put("bookingDate", b.bookingDate);

        return ResponseEntity.status(HttpStatus.CREATED).body(out);
    }

    @GetMapping("/bookings/{id}")
    public Booking booking(@PathVariable Long id) {
        return bookings.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking ID not found"));
    }

    @PutMapping("/bookings/{id}/cancel")
    public Booking cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @GetMapping("/users/{id}/bookings")
    public List<Booking> history(@PathVariable Long id) {
        return bookings.findByUserIdOrderByBookingDateDesc(id);
    }

    @GetMapping("/users/by-name/{name}/bookings")
    public List<Booking> historyByName(@PathVariable String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }

        return bookings.findByUserNameIgnoreCaseOrderByBookingDateDesc(name);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(
            IllegalArgumentException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(
            IllegalStateException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }
}

package com.movie.reservation.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.movie.reservation.model.Movie;
import com.movie.reservation.model.Seat;
import com.movie.reservation.repo.MovieRepository;
import com.movie.reservation.repo.SeatRepository;
import com.movie.reservation.service.TmdbService;

@RestController
@RequestMapping("/api/tmdb")
@CrossOrigin(origins = "http://localhost:5173")
public class TmdbController {

    private final TmdbService tmdbService;
    private final MovieRepository movies;
    private final SeatRepository seats;

    public TmdbController(
            TmdbService tmdbService,
            MovieRepository movies,
            SeatRepository seats) {
        this.tmdbService = tmdbService;
        this.movies = movies;
        this.seats = seats;
    }

    @GetMapping("/now-playing")
    public Map<?, ?> nowPlaying(
            @RequestParam(defaultValue = "1") int page) {
        return tmdbService.getNowPlaying(page);
    }

    @GetMapping("/upcoming")
    public Map<?, ?> upcoming(
            @RequestParam(defaultValue = "1") int page) {
        return tmdbService.getUpcoming(page);
    }

    @GetMapping("/popular")
    public Map<?, ?> popular(
            @RequestParam(defaultValue = "1") int page) {
        return tmdbService.getPopular(page);
    }

    @GetMapping("/search")
    public Map<?, ?> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page) {
        return tmdbService.searchMovies(query, page);
    }

    @GetMapping("/details/{id}")
    public Map<?, ?> details(@PathVariable Long id) {
        return tmdbService.getMovieDetails(id);
    }

    @PostMapping("/import/{id}")
    @Transactional
    public Movie importMovie(@PathVariable Long id) {

        var existing = movies.findByTmdbId(id);

        if (existing.isPresent()) {
            return existing.get();
        }

        Map<?, ?> data = tmdbService.getMovieDetails(id);

        Movie movie = new Movie();
        movie.tmdbId = id;
        movie.title = String.valueOf(data.get("title"));
        movie.genre = "Cinema";
        movie.overview = String.valueOf(data.get("overview"));
        movie.releaseDate = String.valueOf(data.get("release_date"));

        Object rating = data.get("vote_average");
        movie.rating = rating instanceof Number
                ? ((Number) rating).doubleValue() : 0.0;

        Object poster = data.get("poster_path");
        movie.poster = poster == null ? ""
                : "https://image.tmdb.org/t/p/w500" + poster;

        movie.showTime = LocalDateTime.now()
                .plusHours(3)
                .withSecond(0)
                .withNano(0)
                .toString();

        movies.save(movie);

        for (int i = 1; i <= 20; i++) {
            String seat = i <= 10
                    ? "A" + i
                    : "B" + (i - 10);

            seats.save(new Seat(movie, seat));
        }

        return movie;
    }
}
package com.movie.reservation.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.movie.reservation.model.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Optional<Movie> findByTmdbId(Long tmdbId);
}
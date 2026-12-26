package com.movie.reservation.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class TmdbService {

    private final RestClient restClient;

    public TmdbService(
            @Value("${tmdb.read-token}") String token) {

        this.restClient = RestClient.builder()
                .baseUrl("https://api.themoviedb.org/3")
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        "application/json"
                )
                .build();
    }

    public Map<?, ?> getNowPlaying(int page) {
        return restClient.get()
                .uri("/movie/now_playing?language=en-US&page={page}", page)
                .retrieve()
                .body(Map.class);
    }

    public Map<?, ?> getUpcoming(int page) {
        return restClient.get()
                .uri("/movie/upcoming?language=en-US&page={page}", page)
                .retrieve()
                .body(Map.class);
    }

    public Map<?, ?> getPopular(int page) {
        return restClient.get()
                .uri("/movie/popular?language=en-US&page={page}", page)
                .retrieve()
                .body(Map.class);
    }

    public Map<?, ?> searchMovies(String query, int page) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("query", query)
                        .queryParam("language", "en-US")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(Map.class);
    }

    public Map<?, ?> getMovieDetails(Long id) {
        return restClient.get()
                .uri("/movie/{id}?language=en-US", id)
                .retrieve()
                .body(Map.class);
    }
}
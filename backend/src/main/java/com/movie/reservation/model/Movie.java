package com.movie.reservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true)
    public Long tmdbId;

    public String title;
    public String genre;
    public String showTime;
    public String poster;

    @Column(length = 2000)
    public String overview;

    public Double rating;
    public String releaseDate;

    public Movie() {}

    public Movie(String title, String genre, String showTime, String poster) {
        this.title = title;
        this.genre = genre;
        this.showTime = showTime;
        this.poster = poster;
    }
}
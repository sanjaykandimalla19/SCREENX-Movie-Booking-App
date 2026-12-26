package com.movie.reservation.model;
import jakarta.persistence.*;
@Entity @Table(name="seats", uniqueConstraints=@UniqueConstraint(columnNames={"movie_id","seatNumber"}))
public class Seat {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Movie movie;
 public String seatNumber;
 public boolean booked=false;
 public Seat() {}
 public Seat(Movie movie,String seatNumber){this.movie=movie;this.seatNumber=seatNumber;}
}

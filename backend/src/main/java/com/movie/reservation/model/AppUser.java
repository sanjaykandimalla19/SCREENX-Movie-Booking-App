package com.movie.reservation.model;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String name;
 public AppUser() {}
 public AppUser(String name){this.name=name;}
}

package com.movie.reservation.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;
@Entity @Table(name="bookings", uniqueConstraints=@UniqueConstraint(name="uk_booking_idempotency_key", columnNames="idempotency_key"))
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Movie movie;
 @ManyToOne(optional=false) public AppUser user;
 @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="booking_seats", joinColumns=@JoinColumn(name="booking_id"))
 @Column(name="seat_number") public List<String> seatNumbers=new ArrayList<>();
 public LocalDateTime bookingDate;
 public double totalAmount;
 @Column(name="idempotency_key", length=80) public String idempotencyKey;
 @Enumerated(EnumType.STRING) public Status status;
 public enum Status { CONFIRMED, CANCELLED }
 public Booking() {}
}

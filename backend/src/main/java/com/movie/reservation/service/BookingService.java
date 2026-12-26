package com.movie.reservation.service;
import com.movie.reservation.model.*;
import com.movie.reservation.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class BookingService {
 private final MovieRepository movies; private final UserRepository users; private final SeatRepository seats; private final BookingRepository bookings;
 public BookingService(MovieRepository m,UserRepository u,SeatRepository s,BookingRepository b){movies=m;users=u;seats=s;bookings=b;}
 private static int seatOrder(String value){String row=value.substring(0,1); int number=Integer.parseInt(value.substring(1)); return (row.charAt(0)-'A')*100+number;}
 @Transactional
 public Booking reserve(Long movieId,String userName,List<String> requested,String idempotencyKey) {
  if(movieId==null) throw new IllegalArgumentException("Movie is required");
  if(userName==null || userName.isBlank() || userName.trim().length()>80) throw new IllegalArgumentException("Enter a customer name (maximum 80 characters)");
  if(requested==null || requested.isEmpty()) throw new IllegalArgumentException("Select at least one seat");
  if(requested.size()>6) throw new IllegalArgumentException("You can book a maximum of 6 seats");
  List<String> clean=requested.stream().map(x->x==null?"":x.trim().toUpperCase(Locale.ROOT)).toList();
  if(clean.stream().anyMatch(x->!x.matches("[A-Z][1-9][0-9]?"))) throw new IllegalArgumentException("Seat numbers must be valid, such as A1 or B10");
  if(new HashSet<>(clean).size()!=clean.size()) throw new IllegalArgumentException("Duplicate seats in request");
  if(idempotencyKey!=null && !idempotencyKey.isBlank()){
   Optional<Booking> previous=bookings.findByIdempotencyKey(idempotencyKey);
   if(previous.isPresent()) return previous.get();
  }
  Movie movie=movies.findById(movieId).orElseThrow(()->new IllegalArgumentException("Movie not found"));
  if(movie.showTime!=null && movie.showTime.matches("\\d{4}-.*")) {
   try { if(!LocalDateTime.parse(movie.showTime).isAfter(LocalDateTime.now())) throw new IllegalStateException("This movie has already started; booking is closed"); }
   catch(DateTimeParseException ex){throw new IllegalStateException("Movie show time is incorrectly configured");}
  }
  List<Seat> locked=seats.lockSeats(movieId,clean);
  if(locked.size()!=clean.size()) throw new IllegalArgumentException("One or more seat numbers do not exist for this movie");
  if(locked.stream().anyMatch(s->s.booked)) throw new IllegalStateException("One or more selected seats are already booked. Refresh seat availability.");
  AppUser user=users.findFirstByNameIgnoreCase(userName.trim()).orElseGet(()->users.save(new AppUser(userName.trim())));
  double subtotal=clean.size()*150.0, discount=clean.size()>=4?subtotal*.15:0;
  Booking booking=new Booking(); booking.movie=movie; booking.user=user; booking.seatNumbers=new ArrayList<>(clean); booking.seatNumbers.sort(Comparator.comparingInt(BookingService::seatOrder));
  booking.bookingDate=LocalDateTime.now(); booking.totalAmount=subtotal-discount; booking.status=Booking.Status.CONFIRMED; booking.idempotencyKey=(idempotencyKey==null||idempotencyKey.isBlank())?null:idempotencyKey;
  bookings.save(booking); locked.forEach(s->s.booked=true); seats.saveAll(locked);
  return booking;
 }
 @Transactional
 public Booking cancel(Long id) {
  Booking b=bookings.findByIdForUpdate(id).orElseThrow(()->new IllegalArgumentException("Booking ID not found"));
  if(b.status==Booking.Status.CANCELLED) throw new IllegalStateException("Booking is already cancelled");
  List<Seat> locked=seats.lockSeats(b.movie.id,b.seatNumbers);
  if(locked.size()!=b.seatNumbers.size()) throw new IllegalStateException("Could not locate all seats for this booking");
  locked.forEach(s->s.booked=false); seats.saveAll(locked); b.status=Booking.Status.CANCELLED; return bookings.save(b);
 }
}

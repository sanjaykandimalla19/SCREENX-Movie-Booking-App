package com.movie.reservation.config;
import com.movie.reservation.model.*;
import com.movie.reservation.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.time.LocalDateTime;
@Configuration
public class DataSeeder {
 @Bean CommandLineRunner seed(MovieRepository movies,SeatRepository seats){
  return args->{
   Movie a=movies.findAll().stream().filter(m->m.title.equals("Devara")).findFirst().orElseGet(()->movies.save(new Movie("Devara","Action / Drama","","")));
   Movie b=movies.findAll().stream().filter(m->m.title.equals("Kalki 2898 AD")).findFirst().orElseGet(()->movies.save(new Movie("Kalki 2898 AD","Sci-Fi / Action","","")));
   // Demo showtimes are set into the future at startup so the assessment cutoff rule is testable.
   if(a.showTime==null || !a.showTime.matches("\\d{4}-.*")) a.showTime=LocalDateTime.now().plusHours(3).withSecond(0).withNano(0).toString();
   if(b.showTime==null || !b.showTime.matches("\\d{4}-.*")) b.showTime=LocalDateTime.now().plusHours(6).withSecond(0).withNano(0).toString();
   movies.save(a); movies.save(b);
   for(Movie m:new Movie[]{a,b}) for(int i=1;i<=20;i++){String seatNo=(i<=10?"A":"B")+(i<=10?i:i-10);if(seats.findByMovieIdOrderBySeatNumber(m.id).stream().noneMatch(s->s.seatNumber.equals(seatNo))) seats.save(new Seat(m,seatNo));}
  };
 }
}

package com.movie.reservation.repo;
import com.movie.reservation.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser,Long> { Optional<AppUser> findFirstByNameIgnoreCase(String name); }

-- CineReserve database schema (MySQL 8+)
CREATE DATABASE IF NOT EXISTS movie_reservation CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE movie_reservation;

CREATE TABLE IF NOT EXISTS movies (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255), genre VARCHAR(255), show_time VARCHAR(255), poster VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS seats (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  movie_id BIGINT NOT NULL, seat_number VARCHAR(255), booked BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_seat_movie FOREIGN KEY (movie_id) REFERENCES movies(id),
  CONSTRAINT uk_movie_seat UNIQUE (movie_id, seat_number)
);
CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  movie_id BIGINT NOT NULL, user_id BIGINT NOT NULL, booking_date DATETIME(6),
  total_amount DOUBLE NOT NULL, status VARCHAR(32), idempotency_key VARCHAR(80),
  CONSTRAINT fk_booking_movie FOREIGN KEY (movie_id) REFERENCES movies(id),
  CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT uk_booking_idempotency_key UNIQUE (idempotency_key)
);
CREATE TABLE IF NOT EXISTS booking_seats (
  booking_id BIGINT NOT NULL, seat_number VARCHAR(255),
  CONSTRAINT fk_booking_seats_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- Demo movies and their 20 seats are inserted by Spring Boot DataSeeder on first startup.
-- Hibernate ddl-auto=update also creates/adds any missing mapped columns and constraints.

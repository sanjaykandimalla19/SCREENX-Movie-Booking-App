import React, { useEffect, useState } from 'react';

const API = 'https://screenx-movie-booking-app.onrender.com/api';
const IMG = 'https://image.tmdb.org/t/p/w500';

export default function App() {
  const [category, setCategory] = useState('now-playing');
  const [movies, setMovies] = useState([]);
  const [movie, setMovie] = useState(null);
  const [seats, setSeats] = useState([]);
  const [selected, setSelected] = useState([]);
  const [name, setName] = useState(
    localStorage.getItem('cineCustomerName') || ''
  );
  const [search, setSearch] = useState('');
  const [history, setHistory] = useState([]);
  const [booking, setBooking] = useState(null);
  const [view, setView] = useState('movies');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');

  async function request(url, options = {}) {
    const response = await fetch(API + url, options);
    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(data.error || `Error ${response.status}`);
    }

    return data;
  }

  async function loadMovies(type = category) {
    setLoading(true);
    setMessage('');

    try {
      const data = await request(`/tmdb/${type}?page=1`);

      setMovies(data.results || []);
      setMovie(null);
      setSeats([]);
      setSelected([]);
      setView('movies');
    } catch (e) {
      setMessage('Unable to load movies: ' + e.message);
    } finally {
      setLoading(false);
    }
  }

  async function searchMovies() {
    if (!search.trim()) {
      loadMovies(category);
      return;
    }

    setLoading(true);

    try {
      const data = await request(
        `/tmdb/search?query=${encodeURIComponent(search)}`
      );

      setMovies(data.results || []);
      setMovie(null);
      setSeats([]);
      setSelected([]);
      setMessage('');
    } catch (e) {
      setMessage(e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadMovies('now-playing');
  }, []);

  async function chooseMovie(m) {
    setLoading(true);
    setMessage('');

    try {
      const imported = await request(`/tmdb/import/${m.id}`, {
        method: 'POST'
      });

      setMovie(imported);
      setSelected([]);

      const data = await request(`/movies/${imported.id}/seats`);

      setSeats(data);
      setView('booking');

      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      });
    } catch (e) {
      setMessage('Could not select movie: ' + e.message);
    } finally {
      setLoading(false);
    }
  }

  function toggleSeat(number) {
    setSelected(current => {
      if (current.includes(number)) {
        return current.filter(s => s !== number);
      }

      if (current.length >= 6) {
        setMessage('You can select a maximum of 6 seats.');
        return current;
      }

      return [...current, number];
    });
  }

  async function reserve() {
    if (!movie || !name.trim() || selected.length === 0) {
      return;
    }

    setLoading(true);
    setMessage('');

    localStorage.setItem('cineCustomerName', name.trim());

    let key = sessionStorage.getItem('cinePendingBookingKey');

    if (!key) {
      key = crypto.randomUUID();
      sessionStorage.setItem('cinePendingBookingKey', key);
    }

    try {
      const data = await request('/bookings', {
        method: 'POST',

        headers: {
          'Content-Type': 'application/json',
          'Idempotency-Key': key
        },

        body: JSON.stringify({
          movieId: movie.id,
          userName: name.trim(),
          seats: selected
        })
      });

      sessionStorage.removeItem('cinePendingBookingKey');

      setBooking(data);
      setSelected([]);
      setView('confirmation');

      const updated = await request(
        `/movies/${movie.id}/seats`
      );

      setSeats(updated);
    } catch (e) {
      setMessage(e.message);
    } finally {
      setLoading(false);
    }
  }

  async function refreshHistory() {
    if (!name.trim()) {
      setMessage('Enter your name before viewing bookings.');
      return;
    }

    setLoading(true);

    try {
      const data = await request(
        `/users/by-name/${encodeURIComponent(name.trim())}/bookings`
      );

      setHistory(data);
      setView('history');
      setMessage('');
    } catch (e) {
      setMessage(e.message);
    } finally {
      setLoading(false);
    }
  }

  async function cancelBooking(id) {
    if (!window.confirm(`Cancel booking #${id}?`)) {
      return;
    }

    try {
      await request(`/bookings/${id}/cancel`, {
        method: 'PUT'
      });

      setMessage('Booking cancelled successfully.');

      await refreshHistory();

      if (movie) {
        const updated = await request(
          `/movies/${movie.id}/seats`
        );

        setSeats(updated);
      }
    } catch (e) {
      setMessage(e.message);
    }
  }

  const subtotal = selected.length * 150;
  const discount = selected.length >= 4 ? subtotal * 0.15 : 0;

  function changeCategory(type) {
    setCategory(type);
    setSearch('');
    loadMovies(type);
  }

  return (
    <main>

      {/* HEADER */}

      <header>
        <div className="brand">
          SCREEN<span>X</span>
        </div>

        <nav>
          <button
            onClick={() => {
              setView('movies');
              setMovie(null);
              loadMovies(category);
            }}
          >
            Movies
          </button>

          <button onClick={refreshHistory}>
            My Bookings
          </button>
        </nav>
      </header>

      {/* MOVIES PAGE */}

      {view === 'movies' && (
        <>

          <section className="hero">
            <p className="eyebrow">
              YOUR MOVIE NIGHT STARTS HERE
            </p>

            <h1>
              Discover movies.<br />
              Book your <em>perfect</em> seat.
            </h1>

            <p>
              Explore movies, choose your seats and enjoy the show.
            </p>
            <div className="hero-meta">
              <span>✦ PREMIUM CINEMA EXPERIENCE</span>
              <span>4K VISUALS&nbsp; · &nbsp;DOLBY SOUND</span>
            </div>
          </section>

          {message && (
            <div className="notice">
              {message}
            </div>
          )}

          <section className="panel">

            <div className="sectionhead">
              <div>
                <p className="eyebrow">
                  EXPLORE CINEMA
                </p>

                <h2>Discover movies</h2>
              </div>
            </div>

            {/* CATEGORIES */}

            <div className="categories">

              <button
                className={
                  category === 'now-playing' ? 'active' : ''
                }
                onClick={() => changeCategory('now-playing')}
              >
                Now Playing
              </button>

              <button
                className={
                  category === 'popular' ? 'active' : ''
                }
                onClick={() => changeCategory('popular')}
              >
                Popular
              </button>

              <button
                className={
                  category === 'upcoming' ? 'active' : ''
                }
                onClick={() => changeCategory('upcoming')}
              >
                Upcoming
              </button>

            </div>

            {/* SEARCH */}

            <div className="searchbar">

              <input
                value={search}
                onChange={e => setSearch(e.target.value)}
                onKeyDown={e =>
                  e.key === 'Enter' && searchMovies()
                }
                placeholder="Search movies..."
              />

              <button
                className="primary"
                onClick={searchMovies}
              >
                Search
              </button>

            </div>

            {loading && (
              <p className="empty">
                Loading movies...
              </p>
            )}

            {!loading && movies.length === 0 && (
              <p className="empty">
                No movies found.
              </p>
            )}

            {/* MOVIE CARDS */}

            <div className="tmdbgrid">

              {movies.map(m => (

                <article
                  className="tmdbcard"
                  key={m.id}
                  onClick={() => chooseMovie(m)}
                >

                  {m.poster_path ? (

                    <img
                      src={IMG + m.poster_path}
                      alt={m.title}
                    />

                  ) : (

                    <div className="poster">
                      🎬
                    </div>

                  )}

                  <div className="tmdbinfo">

                    <h3>
                      {m.title || m.name}
                    </h3>

                    <p>
                      ⭐ {Number(m.vote_average || 0).toFixed(1)} / 10
                    </p>

                    <small>
                      {m.release_date || 'Release date unavailable'}
                    </small>

                    <button className="primary">
                      Book Now →
                    </button>

                  </div>

                </article>

              ))}

            </div>

          </section>

        </>
      )}

      {/* BOOKING PAGE */}

      {view === 'booking' && movie && (

        <section className="panel">

          <button
            className="secondary"
            onClick={() => setView('movies')}
          >
            ← Back to movies
          </button>

          <p className="eyebrow">
            SELECT YOUR SEATS
          </p>

          <h2>{movie.title}</h2>

          <p className="muted">
            Choose up to six seats. Book four or more to get 15% off.
          </p>

          <div className="screen">
            SCREEN
          </div>

          {/* SEAT GRID */}

          <div className="seatgrid">

            {seats.map(s => (

              <button
                key={s.seatNumber}
                disabled={s.status === 'BOOKED'}
                onClick={() => toggleSeat(s.seatNumber)}
                className={
                  'seat ' +
                  (
                    s.status === 'BOOKED'
                      ? 'booked'
                      : selected.includes(s.seatNumber)
                        ? 'selected'
                        : ''
                  )
                }
              >
                {s.seatNumber}
              </button>

            ))}

          </div>

          {/* SEAT LEGEND */}

          <div className="legend">
            <span>🟩 Available</span>
            <span>🟦 Selected</span>
            <span>🟥 Booked</span>
          </div>

          {/* CHECKOUT */}

          <div className="checkout">

            <div>

              <label>Your name</label>

              <input
                value={name}
                onChange={e => setName(e.target.value)}
                placeholder="Enter your name"
              />

            </div>

            <div className="amount">

              <small>
                {selected.length} seats × ₹150
              </small>

              <h2>
                ₹{(subtotal - discount).toFixed(2)}
              </h2>

              {discount > 0 && (
                <small className="green">
                  15% discount applied
                </small>
              )}

            </div>

            <button
              className="primary"
              disabled={
                !selected.length ||
                !name.trim() ||
                loading
              }
              onClick={reserve}
            >
              {loading
                ? 'Processing...'
                : 'Confirm Booking →'}
            </button>

          </div>

          {message && (
            <div className="notice">
              {message}
            </div>
          )}

        </section>

      )}

      {/* BOOKING CONFIRMATION */}

      {view === 'confirmation' && booking && (

        <section className="panel confirmation">

          <div className="check">
            ✓
          </div>

          <p className="eyebrow">
            RESERVATION COMPLETE
          </p>

          <h2>Booking Confirmed!</h2>

          <p>
            Your seats are reserved. Enjoy the movie.
          </p>

          <div className="details">

            <p>
              <b>Booking ID</b>
              <span>BK{booking.bookingId}</span>
            </p>

            <p>
              <b>Customer</b>
              <span>{booking.user}</span>
            </p>

            <p>
              <b>Movie</b>
              <span>{booking.movie}</span>
            </p>

            <p>
              <b>Seats</b>
              <span>{booking.seats.join(', ')}</span>
            </p>

            <p>
              <b>Discount</b>
              <span>
                ₹{Number(booking.discount).toFixed(2)}
              </span>
            </p>

            <p>
              <b>Final amount</b>
              <span>
                ₹{Number(booking.totalAmount).toFixed(2)}
              </span>
            </p>

            <p>
              <b>Status</b>
              <span className="green">
                {booking.status}
              </span>
            </p>

          </div>

          <button
            className="primary"
            onClick={() => {
              setView('movies');
              setBooking(null);
            }}
          >
            Book Another Movie
          </button>

        </section>

      )}

      {/* BOOKING HISTORY */}

      {view === 'history' && (

        <section className="panel">

          <p className="eyebrow">
            YOUR RESERVATIONS
          </p>

          <h2>Booking History</h2>

          <p className="muted">
            Customer: {name}
          </p>

          {history.length === 0 && (
            <p className="empty">
              No bookings found.
            </p>
          )}

          {history.map(b => (

            <article
              className="historycard"
              key={b.id}
            >

              <div>

                <strong>
                  Booking #{b.id} · {b.movie.title}
                </strong>

                <p>
                  Seats: {b.seatNumbers.join(', ')}
                </p>

                <p>
                  Amount: ₹{Number(b.totalAmount).toFixed(2)}
                </p>

                <small>
                  Status: {b.status}
                </small>

              </div>

              {b.status === 'CONFIRMED' && (

                <button
                  className="cancel"
                  onClick={() => cancelBooking(b.id)}
                >
                  Cancel Booking
                </button>

              )}

            </article>

          ))}

          <button
            className="secondary"
            onClick={() => setView('movies')}
          >
            Back to Movies
          </button>

        </section>

      )}

      <footer className="site-footer">
        <div className="footer-brand">SCREEN<span>X</span></div>
        <p>Every seat. Every scene. An experience worth remembering.</p>
        <small>© 2026 SCREENX CINEMA · PREMIUM MOVIE RESERVATIONS</small>
      </footer>
    </main>
  );
}

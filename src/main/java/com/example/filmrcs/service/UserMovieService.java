package com.example.filmrcs.service;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.entity.UserMovie;
import com.example.filmrcs.repository.MovieRepository;
import com.example.filmrcs.repository.OrderRepository;
import com.example.filmrcs.repository.ShowtimeRepository;
import com.example.filmrcs.repository.UserMovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UserMovieService {

    private final UserMovieRepository userMovieRepository;
    private final OrderRepository orderRepository;
    private final MovieRepository movieRepository;

    @Autowired
    public UserMovieService(UserMovieRepository userMovieRepository, 
                            OrderRepository orderRepository,
                            MovieRepository movieRepository) {
        this.userMovieRepository = userMovieRepository;
        this.orderRepository = orderRepository;
        this.movieRepository = movieRepository;
    }

    @Transactional
    public void addToWantToWatch(User user, Movie movie) {
        Optional<UserMovie> existing = userMovieRepository.findByUserAndMovie(user, movie);
        
        if (existing.isPresent()) {
            UserMovie userMovie = existing.get();
            if (userMovie.getStatus() != UserMovie.WatchStatus.WANT_TO_WATCH) {
                userMovie.setStatus(UserMovie.WatchStatus.WANT_TO_WATCH);
                userMovieRepository.save(userMovie);
            }
        } else {
            UserMovie userMovie = new UserMovie();
            userMovie.setUser(user);
            userMovie.setMovie(movie);
            userMovie.setStatus(UserMovie.WatchStatus.WANT_TO_WATCH);
            userMovieRepository.save(userMovie);
        }
    }

    @Transactional
    public void removeFromWantToWatch(User user, Movie movie) {
        Optional<UserMovie> existing = userMovieRepository.findByUserAndMovie(user, movie);
        existing.ifPresent(userMovie -> {
            if (userMovie.getStatus() == UserMovie.WatchStatus.WANT_TO_WATCH) {
                userMovieRepository.delete(userMovie);
            }
        });
    }

    @Transactional
    public void markAsWatched(User user, Movie movie) {
        Optional<UserMovie> existing = userMovieRepository.findByUserAndMovie(user, movie);
        
        if (existing.isPresent()) {
            UserMovie userMovie = existing.get();
            if (userMovie.getStatus() != UserMovie.WatchStatus.WATCHED) {
                userMovie.setStatus(UserMovie.WatchStatus.WATCHED);
                userMovieRepository.save(userMovie);
            }
        } else {
            UserMovie userMovie = new UserMovie();
            userMovie.setUser(user);
            userMovie.setMovie(movie);
            userMovie.setStatus(UserMovie.WatchStatus.WATCHED);
            userMovieRepository.save(userMovie);
        }
    }

    @Transactional
    public void rateMovie(User user, Movie movie, int rating) {
        if (rating < 1 || rating > 10) {
            throw new IllegalArgumentException("评分必须在1-10之间");
        }

        Optional<UserMovie> existing = userMovieRepository.findByUserAndMovie(user, movie);
        
        if (existing.isPresent()) {
            UserMovie userMovie = existing.get();
            userMovie.setRating(rating);
            userMovieRepository.save(userMovie);
        } else {
            UserMovie userMovie = new UserMovie();
            userMovie.setUser(user);
            userMovie.setMovie(movie);
            userMovie.setStatus(UserMovie.WatchStatus.WATCHED);
            userMovie.setRating(rating);
            userMovieRepository.save(userMovie);
        }

        updateMovieAverageRating(movie);
    }

    @Transactional
    public void updateMovieAverageRating(Movie movie) {
        Double averageRating = userMovieRepository.calculateAverageRating(movie.getId());
        movie.setRating(averageRating);
        movieRepository.save(movie);
    }

    public Optional<Integer> getUserRating(String username, Long movieId) {
        Optional<UserMovie> userMovie = userMovieRepository.findByUsernameAndMovieId(username, movieId);
        return userMovie.map(UserMovie::getRating);
    }

    public Double getMovieAverageRating(Long movieId) {
        return userMovieRepository.calculateAverageRating(movieId);
    }

    public Page<UserMovie> getWantToWatchMovies(String username, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return userMovieRepository.findByUsernameAndStatusWithMovie(username, UserMovie.WatchStatus.WANT_TO_WATCH, pageable);
    }

    public Page<UserMovie> getWatchedMovies(String username, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return userMovieRepository.findByUsernameAndStatusWithMovie(username, UserMovie.WatchStatus.WATCHED, pageable);
    }

    public long countWantToWatch(String username) {
        return userMovieRepository.countByUsernameAndStatus(username, UserMovie.WatchStatus.WANT_TO_WATCH);
    }

    public long countWatched(String username) {
        return userMovieRepository.countByUsernameAndStatus(username, UserMovie.WatchStatus.WATCHED);
    }

    public List<Long> getWantToWatchMovieIds(String username) {
        return userMovieRepository.findMovieIdsByUsernameAndStatus(username, UserMovie.WatchStatus.WANT_TO_WATCH);
    }

    public List<Long> getWatchedMovieIds(String username) {
        return userMovieRepository.findMovieIdsByUsernameAndStatus(username, UserMovie.WatchStatus.WATCHED);
    }

    public boolean isWantToWatch(String username, Long movieId) {
        Optional<UserMovie> userMovie = userMovieRepository.findByUsernameAndMovieId(username, movieId);
        return userMovie.isPresent() && userMovie.get().getStatus() == UserMovie.WatchStatus.WANT_TO_WATCH;
    }

    public boolean isWatched(String username, Long movieId) {
        Optional<UserMovie> userMovie = userMovieRepository.findByUsernameAndMovieId(username, movieId);
        return userMovie.isPresent() && userMovie.get().getStatus() == UserMovie.WatchStatus.WATCHED;
    }

    @Transactional
    public void syncWatchedFromOrders(User user) {
        LocalDate today = LocalDate.now();
        List<Movie> moviesFromPastOrders = orderRepository.findDistinctMoviesByUserAndShowtimeDateBefore(user, today);
        
        for (Movie movie : moviesFromPastOrders) {
            Optional<UserMovie> existing = userMovieRepository.findByUserAndMovie(user, movie);
            if (existing.isEmpty() || existing.get().getStatus() != UserMovie.WatchStatus.WATCHED) {
                if (existing.isPresent()) {
                    UserMovie userMovie = existing.get();
                    userMovie.setStatus(UserMovie.WatchStatus.WATCHED);
                    userMovieRepository.save(userMovie);
                } else {
                    UserMovie userMovie = new UserMovie();
                    userMovie.setUser(user);
                    userMovie.setMovie(movie);
                    userMovie.setStatus(UserMovie.WatchStatus.WATCHED);
                    userMovieRepository.save(userMovie);
                }
            }
        }
    }
}

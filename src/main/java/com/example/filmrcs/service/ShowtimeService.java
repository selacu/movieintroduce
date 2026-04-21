package com.example.filmrcs.service;

import com.example.filmrcs.entity.Cinema;
import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.Showtime;
import com.example.filmrcs.repository.ShowtimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ShowtimeService {
    private final ShowtimeRepository showtimeRepository;

    @Autowired
    public ShowtimeService(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    public List<Showtime> getShowtimesByMovie(Movie movie) {
        return showtimeRepository.findByMovie(movie);
    }

    public List<Showtime> getShowtimesByMovieAndDate(Movie movie, LocalDate date) {
        return showtimeRepository.findByMovieAndDate(movie, date);
    }

    public List<LocalDate> getAvailableDatesByMovie(Movie movie) {
        return showtimeRepository.findDistinctDatesByMovie(movie);
    }

    public List<Cinema> getAvailableCinemasByMovieAndDate(Movie movie, LocalDate date) {
        return showtimeRepository.findDistinctCinemasByMovieAndDate(movie, date);
    }

    public List<Showtime> getShowtimesByMovieDateAndCinema(Movie movie, LocalDate date, Long cinemaId) {
        return showtimeRepository.findByMovieAndDateAndCinemaId(movie, date, cinemaId);
    }

    public Optional<Showtime> getShowtimeById(Long id) {
        return showtimeRepository.findById(id);
    }

    public Showtime saveShowtime(Showtime showtime) {
        return showtimeRepository.save(showtime);
    }

    public long countShowtimes() {
        return showtimeRepository.count();
    }

    public void saveAllShowtimes(List<Showtime> showtimes) {
        showtimeRepository.saveAll(showtimes);
    }
}

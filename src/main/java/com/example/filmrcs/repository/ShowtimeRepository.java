package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    List<Showtime> findByMovie(Movie movie);
    
    List<Showtime> findByMovieAndDate(Movie movie, LocalDate date);
    
    @Query("SELECT DISTINCT s.date FROM Showtime s WHERE s.movie = :movie ORDER BY s.date")
    List<LocalDate> findDistinctDatesByMovie(@Param("movie") Movie movie);
    
    @Query("SELECT DISTINCT s.cinema FROM Showtime s WHERE s.movie = :movie AND s.date = :date")
    List<com.example.filmrcs.entity.Cinema> findDistinctCinemasByMovieAndDate(@Param("movie") Movie movie, @Param("date") LocalDate date);
    
    List<Showtime> findByMovieAndDateAndCinemaId(Movie movie, LocalDate date, Long cinemaId);
}

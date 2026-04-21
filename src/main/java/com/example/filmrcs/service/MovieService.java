package com.example.filmrcs.service;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    @Autowired
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }

    public List<Movie> getLatestMovies() {
        return movieRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public List<Movie> getHotMovies() {
        return movieRepository.findTop20ByIsHotTrueOrderByRatingDesc();
    }

    @Transactional
    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    @Transactional
    public void saveAllMovies(List<Movie> movies) {
        movieRepository.saveAll(movies);
    }

    public long countMovies() {
        return movieRepository.count();
    }
}

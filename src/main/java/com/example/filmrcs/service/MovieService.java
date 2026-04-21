package com.example.filmrcs.service;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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
    
    public List<Movie> searchByTitle(String title) {
        if (!StringUtils.hasText(title)) {
            return List.of();
        }
        return movieRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(title);
    }
    
    public List<Movie> searchByDirector(String director) {
        if (!StringUtils.hasText(director)) {
            return List.of();
        }
        return movieRepository.findByDirectorContainingIgnoreCaseOrderByCreatedAtDesc(director);
    }
    
    public List<Movie> searchByGenre(String genre) {
        if (!StringUtils.hasText(genre)) {
            return List.of();
        }
        return movieRepository.findByGenreContainingIgnoreCaseOrderByCreatedAtDesc(genre);
    }
    
    public List<Movie> searchByActors(String actors) {
        if (!StringUtils.hasText(actors)) {
            return List.of();
        }
        return movieRepository.findByActorsContainingIgnoreCaseOrderByCreatedAtDesc(actors);
    }
    
    public List<Movie> searchByKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }
        return movieRepository.searchByKeyword(keyword.trim());
    }
    
    public List<Movie> advancedSearch(String title, String director, String genre, String actors) {
        boolean hasTitle = StringUtils.hasText(title);
        boolean hasDirector = StringUtils.hasText(director);
        boolean hasGenre = StringUtils.hasText(genre);
        boolean hasActors = StringUtils.hasText(actors);
        
        if (!hasTitle && !hasDirector && !hasGenre && !hasActors) {
            return List.of();
        }
        
        return movieRepository.advancedSearch(
            hasTitle ? title.trim() : null,
            hasDirector ? director.trim() : null,
            hasGenre ? genre.trim() : null,
            hasActors ? actors.trim() : null
        );
    }
    
    public List<String> getAllGenres() {
        return movieRepository.findAllDistinctGenres();
    }
}

package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByIsHotTrueOrderByCreatedAtDesc();
    
    List<Movie> findAllByOrderByCreatedAtDesc();
    
    List<Movie> findTop20ByOrderByCreatedAtDesc();
    
    List<Movie> findTop20ByIsHotTrueOrderByRatingDesc();
}

package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByIsHotTrueOrderByCreatedAtDesc();
    
    List<Movie> findAllByOrderByCreatedAtDesc();
    
    List<Movie> findTop20ByOrderByCreatedAtDesc();
    
    List<Movie> findTop20ByIsHotTrueOrderByRatingDesc();
    
    List<Movie> findTop20ByOrderByRatingDesc();
    
    List<Movie> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
    
    List<Movie> findByDirectorContainingIgnoreCaseOrderByCreatedAtDesc(String director);
    
    List<Movie> findByGenreContainingIgnoreCaseOrderByCreatedAtDesc(String genre);
    
    List<Movie> findByActorsContainingIgnoreCaseOrderByCreatedAtDesc(String actors);
    
    @Query("SELECT m FROM Movie m WHERE " +
           "LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.director) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.genre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.actors) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY m.createdAt DESC")
    List<Movie> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT m FROM Movie m WHERE " +
           "(:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:director IS NULL OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))) AND " +
           "(:genre IS NULL OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :genre, '%'))) AND " +
           "(:actors IS NULL OR LOWER(m.actors) LIKE LOWER(CONCAT('%', :actors, '%'))) " +
           "ORDER BY m.createdAt DESC")
    List<Movie> advancedSearch(
        @Param("title") String title,
        @Param("director") String director,
        @Param("genre") String genre,
        @Param("actors") String actors
    );
    
    @Query("SELECT DISTINCT m.genre FROM Movie m WHERE m.genre IS NOT NULL AND m.genre != '' ORDER BY m.genre")
    List<String> findAllDistinctGenres();
}

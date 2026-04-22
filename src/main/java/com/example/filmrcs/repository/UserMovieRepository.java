package com.example.filmrcs.repository;

import com.example.filmrcs.entity.UserMovie;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMovieRepository extends JpaRepository<UserMovie, Long> {
    
    @Query("SELECT um FROM UserMovie um JOIN FETCH um.movie WHERE um.user.username = :username AND um.status = :status ORDER BY um.createdAt DESC")
    Page<UserMovie> findByUsernameAndStatusWithMovie(@Param("username") String username, @Param("status") UserMovie.WatchStatus status, Pageable pageable);

    @Query("SELECT um FROM UserMovie um WHERE um.user.username = :username AND um.movie.id = :movieId")
    Optional<UserMovie> findByUsernameAndMovieId(@Param("username") String username, @Param("movieId") Long movieId);

    @Query("SELECT COUNT(um) FROM UserMovie um WHERE um.user.username = :username AND um.status = :status")
    long countByUsernameAndStatus(@Param("username") String username, @Param("status") UserMovie.WatchStatus status);

    @Query("SELECT um.movie.id FROM UserMovie um WHERE um.user.username = :username AND um.status = :status")
    List<Long> findMovieIdsByUsernameAndStatus(@Param("username") String username, @Param("status") UserMovie.WatchStatus status);

    Optional<UserMovie> findByUserAndMovie(User user, Movie movie);

    @Query("SELECT AVG(um.rating) FROM UserMovie um WHERE um.movie.id = :movieId AND um.rating IS NOT NULL")
    Double calculateAverageRating(@Param("movieId") Long movieId);

    @Query("SELECT um FROM UserMovie um WHERE um.movie.id = :movieId AND um.rating IS NOT NULL")
    List<UserMovie> findRatingsByMovieId(@Param("movieId") Long movieId);
}

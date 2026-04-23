package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Footprint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FootprintRepository extends JpaRepository<Footprint, Long> {
    
    @Query("SELECT f FROM Footprint f JOIN FETCH f.movie WHERE f.user.username = :username ORDER BY f.viewTime DESC")
    Page<Footprint> findByUsernameWithMovie(@Param("username") String username, Pageable pageable);

    @Query("SELECT f FROM Footprint f WHERE f.user.username = :username AND f.movie.id = :movieId")
    Optional<Footprint> findByUsernameAndMovieId(@Param("username") String username, @Param("movieId") Long movieId);

    @Query("SELECT COUNT(f) FROM Footprint f WHERE f.user.username = :username")
    long countByUsername(@Param("username") String username);
}

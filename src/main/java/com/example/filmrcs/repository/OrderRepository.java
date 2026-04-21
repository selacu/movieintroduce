package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.Order;
import com.example.filmrcs.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    
    Order findByOrderNumber(String orderNumber);
    
    @Query("SELECT DISTINCT o.showtime.movie FROM Order o WHERE o.user = :user AND o.showtime.date < :date AND o.status = 'PAID'")
    List<Movie> findDistinctMoviesByUserAndShowtimeDateBefore(@Param("user") User user, @Param("date") LocalDate date);
}

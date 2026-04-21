package com.example.filmrcs.repository;

import com.example.filmrcs.entity.Order;
import com.example.filmrcs.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    
    Order findByOrderNumber(String orderNumber);
}

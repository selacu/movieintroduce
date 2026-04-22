package com.example.filmrcs.service;

import com.example.filmrcs.entity.Order;
import com.example.filmrcs.entity.Showtime;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.repository.OrderRepository;
import com.example.filmrcs.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public Order createOrder(User user, Showtime showtime, String seats, Integer ticketCount, String phone, String remark) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setShowtime(showtime);
        order.setSeats(seats);
        order.setTicketCount(ticketCount);
        order.setTotalAmount(showtime.getPrice() * ticketCount);
        order.setDiscountAmount(0.0);
        order.setFreeTicketsUsed(0);
        order.setBalanceUsed(0.0);
        order.setStatus("PENDING");
        order.setPhone(phone);
        order.setRemark(remark);
        return orderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public Order createOrderWithDiscount(User user, Showtime showtime, String seats, 
                                         Integer ticketCount, String phone, String remark,
                                         Boolean useBalance, Integer freeTicketsToUse) {
        double ticketPrice = showtime.getPrice();
        double totalAmount = ticketPrice * ticketCount;
        
        int actualFreeTicketsToUse = Math.min(freeTicketsToUse, Math.min(user.getFreeTickets(), ticketCount));
        double freeTicketDiscount = actualFreeTicketsToUse * ticketPrice;
        
        double balanceToUse = 0.0;
        double remainingAmount = totalAmount - freeTicketDiscount;
        
        if (useBalance && user.getBalance() > 0 && remainingAmount > 0) {
            balanceToUse = Math.min(user.getBalance(), remainingAmount);
        }
        
        double totalDiscount = freeTicketDiscount + balanceToUse;
        
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setShowtime(showtime);
        order.setSeats(seats);
        order.setTicketCount(ticketCount);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(totalDiscount);
        order.setFreeTicketsUsed(actualFreeTicketsToUse);
        order.setBalanceUsed(balanceToUse);
        
        if (totalDiscount >= totalAmount) {
            order.setStatus("PAID");
            order.setPaidAt(LocalDateTime.now());
        } else {
            order.setStatus("PENDING");
        }
        
        order.setPhone(phone);
        order.setRemark(remark);
        
        if (actualFreeTicketsToUse > 0) {
            user.setFreeTickets(user.getFreeTickets() - actualFreeTicketsToUse);
        }
        if (balanceToUse > 0) {
            user.setBalance(user.getBalance() - balanceToUse);
        }
        userRepository.save(user);
        
        return orderRepository.save(order);
    }

    public Order payOrder(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus("PAID");
            order.setPaidAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        return null;
    }

    public Order cancelOrder(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus("CANCELLED");
            return orderRepository.save(order);
        }
        return null;
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    private String generateOrderNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        Random random = new Random();
        int suffix = random.nextInt(9000) + 1000;
        return "ORD" + timestamp + suffix;
    }
}

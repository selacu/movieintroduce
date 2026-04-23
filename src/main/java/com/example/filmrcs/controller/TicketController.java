package com.example.filmrcs.controller;

import com.example.filmrcs.entity.Cinema;
import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.Order;
import com.example.filmrcs.entity.Showtime;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.service.MovieService;
import com.example.filmrcs.service.ShowtimeService;
import com.example.filmrcs.service.OrderService;
import com.example.filmrcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/ticket")
public class TicketController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    public TicketController(MovieService movieService, ShowtimeService showtimeService, 
                           OrderService orderService, UserService userService) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/movie/{movieId}")
    public String ticketPage(@PathVariable Long movieId, 
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            Model model) {
        Movie movie = movieService.getMovieById(movieId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "电影不存在"));
        
        List<LocalDate> availableDates = showtimeService.getAvailableDatesByMovie(movie);
        
        if (availableDates.isEmpty()) {
            model.addAttribute("movie", movie);
            model.addAttribute("noShowtimes", true);
            return "ticket/select";
        }
        
        LocalDate selectedDate = date;
        if (selectedDate == null) {
            selectedDate = availableDates.get(0);
        }
        
        List<Cinema> availableCinemas = showtimeService.getAvailableCinemasByMovieAndDate(movie, selectedDate);
        
        model.addAttribute("movie", movie);
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("availableCinemas", availableCinemas);
        model.addAttribute("noShowtimes", false);
        
        return "ticket/select";
    }

    @GetMapping("/showtime")
    public String showtimePage(@RequestParam Long movieId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                               @RequestParam Long cinemaId,
                               Model model) {
        Movie movie = movieService.getMovieById(movieId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "电影不存在"));
        
        List<Showtime> showtimes = showtimeService.getShowtimesByMovieDateAndCinema(movie, date, cinemaId);
        
        model.addAttribute("movie", movie);
        model.addAttribute("date", date);
        model.addAttribute("cinemaId", cinemaId);
        model.addAttribute("showtimes", showtimes);
        
        return "ticket/showtime";
    }

    @GetMapping("/seat/{showtimeId}")
    public String seatPage(@PathVariable Long showtimeId, Model model) {
        Showtime showtime = showtimeService.getShowtimeById(showtimeId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "场次不存在"));
        
        List<List<String>> seatMap = generateSeatMap();
        List<String> occupiedSeats = generateOccupiedSeats();
        
        model.addAttribute("showtime", showtime);
        model.addAttribute("seatMap", seatMap);
        model.addAttribute("occupiedSeats", occupiedSeats);
        
        return "ticket/seat";
    }

    @PostMapping("/confirm")
    public String confirmOrder(@RequestParam Long showtimeId,
                               @RequestParam String seats,
                               @RequestParam Integer ticketCount,
                               Model model) {
        Showtime showtime = showtimeService.getShowtimeById(showtimeId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "场次不存在"));
        
        double totalAmount = showtime.getPrice() * ticketCount;
        
        model.addAttribute("showtime", showtime);
        model.addAttribute("seats", seats);
        model.addAttribute("ticketCount", ticketCount);
        model.addAttribute("totalAmount", totalAmount);
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getName())) {
            String username = authentication.getName();
            Optional<User> userOptional = userService.findByUsername(username);
            userOptional.ifPresent(user -> model.addAttribute("user", user));
        }
        
        return "ticket/confirm";
    }

    @PostMapping("/create")
    public String createOrder(@RequestParam Long showtimeId,
                              @RequestParam String seats,
                              @RequestParam Integer ticketCount,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String remark,
                              @RequestParam(required = false, defaultValue = "false") Boolean useBalance,
                              @RequestParam(required = false, defaultValue = "0") Integer freeTicketsToUse,
                              RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login";
        }
        
        String username = authentication.getName();
        Optional<User> userOptional = userService.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return "redirect:/login";
        }
        
        User user = userOptional.get();
        Showtime showtime = showtimeService.getShowtimeById(showtimeId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "场次不存在"));
        
        Order order = orderService.createOrderWithDiscount(
            user, showtime, seats, ticketCount, phone, remark, 
            useBalance, freeTicketsToUse
        );
        
        redirectAttributes.addFlashAttribute("order", order);
        redirectAttributes.addFlashAttribute("success", true);
        
        return "redirect:/ticket/order/" + order.getId();
    }

    @GetMapping("/order/{orderId}")
    public String orderDetail(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "订单不存在"));
        
        model.addAttribute("order", order);
        
        return "ticket/order";
    }

    @GetMapping("/my-orders")
    public String myOrders(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login";
        }
        
        String username = authentication.getName();
        Optional<User> userOptional = userService.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return "redirect:/login";
        }
        
        List<Order> orders = orderService.getOrdersByUser(userOptional.get());
        
        List<Order> pendingOrders = new ArrayList<>();
        List<Order> paidOrders = new ArrayList<>();
        
        for (Order order : orders) {
            if ("PENDING".equals(order.getStatus())) {
                pendingOrders.add(order);
            } else if ("PAID".equals(order.getStatus())) {
                paidOrders.add(order);
            }
        }
        
        model.addAttribute("orders", orders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("paidOrders", paidOrders);
        
        return "ticket/my-orders";
    }

    @PostMapping("/pay/{orderId}")
    public String payOrder(@PathVariable Long orderId, RedirectAttributes redirectAttributes) {
        Order order = orderService.payOrder(orderId);
        if (order != null) {
            redirectAttributes.addFlashAttribute("message", "支付成功！");
        } else {
            redirectAttributes.addFlashAttribute("error", "支付失败！");
        }
        return "redirect:/ticket/order/" + orderId;
    }

    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId, RedirectAttributes redirectAttributes) {
        Order order = orderService.cancelOrder(orderId);
        if (order != null) {
            redirectAttributes.addFlashAttribute("message", "订单已取消！");
        } else {
            redirectAttributes.addFlashAttribute("error", "取消失败！");
        }
        return "redirect:/ticket/order/" + orderId;
    }

    private List<List<String>> generateSeatMap() {
        List<List<String>> seatMap = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
        for (String row : rows) {
            List<String> rowSeats = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                rowSeats.add(row + i);
            }
            seatMap.add(rowSeats);
        }
        return seatMap;
    }

    private List<String> generateOccupiedSeats() {
        List<String> occupied = new ArrayList<>();
        occupied.add("A3");
        occupied.add("A4");
        occupied.add("B5");
        occupied.add("C2");
        occupied.add("C3");
        occupied.add("D7");
        occupied.add("E4");
        occupied.add("E5");
        occupied.add("F1");
        occupied.add("G8");
        occupied.add("G9");
        occupied.add("H6");
        return occupied;
    }
}

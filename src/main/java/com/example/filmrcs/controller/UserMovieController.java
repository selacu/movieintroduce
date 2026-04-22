package com.example.filmrcs.controller;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.entity.UserMovie;
import com.example.filmrcs.service.MovieService;
import com.example.filmrcs.service.UserMovieService;
import com.example.filmrcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class UserMovieController {

    private final UserMovieService userMovieService;
    private final MovieService movieService;
    private final UserService userService;

    @Autowired
    public UserMovieController(UserMovieService userMovieService, 
                               MovieService movieService,
                               UserService userService) {
        this.userMovieService = userMovieService;
        this.movieService = movieService;
        this.userService = userService;
    }

    @PostMapping("/want-to-watch/{movieId}")
    public String addToWantToWatch(@PathVariable Long movieId,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes,
                                    @RequestParam(value = "redirect", defaultValue = "/") String redirectUrl) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        Optional<User> userOptional = userService.findByUsername(username);
        Optional<Movie> movieOptional = movieService.getMovieById(movieId);

        if (userOptional.isPresent() && movieOptional.isPresent()) {
            userMovieService.addToWantToWatch(userOptional.get(), movieOptional.get());
            redirectAttributes.addFlashAttribute("successMessage", "已添加到想看列表");
        }

        return "redirect:" + redirectUrl;
    }

    @PostMapping("/remove-want-to-watch/{movieId}")
    public String removeFromWantToWatch(@PathVariable Long movieId,
                                         @AuthenticationPrincipal UserDetails userDetails,
                                         RedirectAttributes redirectAttributes,
                                         @RequestParam(value = "redirect", defaultValue = "/") String redirectUrl) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        Optional<User> userOptional = userService.findByUsername(username);
        Optional<Movie> movieOptional = movieService.getMovieById(movieId);

        if (userOptional.isPresent() && movieOptional.isPresent()) {
            userMovieService.removeFromWantToWatch(userOptional.get(), movieOptional.get());
            redirectAttributes.addFlashAttribute("successMessage", "已从想看列表移除");
        }

        return "redirect:" + redirectUrl;
    }

    @GetMapping("/want-to-watch")
    public String wantToWatch(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        if (userDetails == null) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        
        userMovieService.syncWatchedFromOrders(userService.findByUsername(username).orElse(null));
        
        Page<UserMovie> wantToWatchPage = userMovieService.getWantToWatchMovies(username, page, size);
        long totalCount = userMovieService.countWantToWatch(username);
        
        model.addAttribute("userMovies", wantToWatchPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", wantToWatchPage.getTotalPages());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("hasPrevious", page > 0);
        model.addAttribute("hasNext", page < wantToWatchPage.getTotalPages() - 1);
        model.addAttribute("pageTitle", "想看列表");
        
        return "user-movies";
    }

    @GetMapping("/watched")
    public String watched(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        if (userDetails == null) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        
        userMovieService.syncWatchedFromOrders(userService.findByUsername(username).orElse(null));
        
        Page<UserMovie> watchedPage = userMovieService.getWatchedMovies(username, page, size);
        long totalCount = userMovieService.countWatched(username);
        
        model.addAttribute("userMovies", watchedPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", watchedPage.getTotalPages());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("hasPrevious", page > 0);
        model.addAttribute("hasNext", page < watchedPage.getTotalPages() - 1);
        model.addAttribute("pageTitle", "已看列表");
        
        return "user-movies";
    }
}

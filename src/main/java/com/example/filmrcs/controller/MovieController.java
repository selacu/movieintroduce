package com.example.filmrcs.controller;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.service.FootprintService;
import com.example.filmrcs.service.MovieService;
import com.example.filmrcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
public class MovieController {

    private final MovieService movieService;
    private final FootprintService footprintService;
    private final UserService userService;

    @Autowired
    public MovieController(MovieService movieService, FootprintService footprintService, UserService userService) {
        this.movieService = movieService;
        this.footprintService = footprintService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Movie> latestMovies = movieService.getLatestMovies();
        List<Movie> hotMovies = movieService.getHotMovies();
        
        model.addAttribute("latestMovies", latestMovies);
        model.addAttribute("hotMovies", hotMovies);
        
        return "index";
    }

    @GetMapping("/movie/{id}")
    public String movieDetail(@PathVariable Long id, Model model) {
        Movie movie = movieService.getMovieById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "电影不存在"));
        
        recordFootprint(movie);
        
        model.addAttribute("movie", movie);
        
        return "detail";
    }

    private void recordFootprint(Movie movie) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getName())) {
            String username = authentication.getName();
            Optional<User> userOptional = userService.findByUsername(username);
            userOptional.ifPresent(user -> footprintService.recordFootprint(user, movie));
        }
    }
}

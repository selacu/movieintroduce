package com.example.filmrcs.controller;

import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchController {

    private final MovieService movieService;

    @Autowired
    public SearchController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "director", required = false) String director,
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "actors", required = false) String actors,
            @RequestParam(value = "type", required = false) String searchType,
            @RequestParam(value = "searchLogic", required = false, defaultValue = "or") String searchLogic,
            Model model) {
        
        List<Movie> movies;
        String searchQuery = "";
        boolean isAdvancedSearch = false;
        boolean useAndLogic = "and".equalsIgnoreCase(searchLogic);
        
        if (StringUtils.hasText(searchType) && "advanced".equals(searchType)) {
            movies = movieService.advancedSearch(title, director, genre, actors);
            isAdvancedSearch = true;
            searchQuery = buildAdvancedSearchQuery(title, director, genre, actors);
        } else if (StringUtils.hasText(keyword)) {
            movies = movieService.searchByMultipleKeywords(keyword, useAndLogic);
            searchQuery = keyword.trim();
        } else if (StringUtils.hasText(title)) {
            movies = movieService.searchByTitle(title);
            searchQuery = title.trim();
        } else if (StringUtils.hasText(director)) {
            movies = movieService.searchByDirector(director);
            searchQuery = director.trim();
        } else if (StringUtils.hasText(genre)) {
            movies = movieService.searchByGenre(genre);
            searchQuery = genre.trim();
        } else if (StringUtils.hasText(actors)) {
            movies = movieService.searchByActors(actors);
            searchQuery = actors.trim();
        } else {
            movies = List.of();
        }
        
        List<String> allGenres = movieService.getAllGenres();
        List<String> keywordList = movieService.splitKeywords(keyword);
        
        model.addAttribute("movies", movies);
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("isAdvancedSearch", isAdvancedSearch);
        model.addAttribute("title", title);
        model.addAttribute("director", director);
        model.addAttribute("genre", genre);
        model.addAttribute("actors", actors);
        model.addAttribute("allGenres", allGenres);
        model.addAttribute("resultCount", movies.size());
        model.addAttribute("searchLogic", searchLogic);
        model.addAttribute("useAndLogic", useAndLogic);
        model.addAttribute("keywordCount", keywordList.size());
        model.addAttribute("keywords", keywordList);
        
        return "search";
    }
    
    @GetMapping("/advanced-search")
    public String advancedSearchPage(Model model) {
        List<String> allGenres = movieService.getAllGenres();
        model.addAttribute("allGenres", allGenres);
        return "advanced-search";
    }
    
    private String buildAdvancedSearchQuery(String title, String director, String genre, String actors) {
        StringBuilder query = new StringBuilder();
        if (StringUtils.hasText(title)) {
            query.append("片名: ").append(title);
        }
        if (StringUtils.hasText(director)) {
            if (query.length() > 0) query.append(" | ");
            query.append("导演: ").append(director);
        }
        if (StringUtils.hasText(genre)) {
            if (query.length() > 0) query.append(" | ");
            query.append("类型: ").append(genre);
        }
        if (StringUtils.hasText(actors)) {
            if (query.length() > 0) query.append(" | ");
            query.append("演员: ").append(actors);
        }
        return query.toString();
    }
}

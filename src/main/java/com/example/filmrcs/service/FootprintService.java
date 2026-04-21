package com.example.filmrcs.service;

import com.example.filmrcs.entity.Footprint;
import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.User;
import com.example.filmrcs.repository.FootprintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class FootprintService {

    private final FootprintRepository footprintRepository;

    @Autowired
    public FootprintService(FootprintRepository footprintRepository) {
        this.footprintRepository = footprintRepository;
    }

    @Transactional
    public void recordFootprint(User user, Movie movie) {
        Optional<Footprint> existingFootprint = footprintRepository.findByUsernameAndMovieId(user.getUsername(), movie.getId());
        
        if (existingFootprint.isPresent()) {
            Footprint footprint = existingFootprint.get();
            footprint.setViewTime(LocalDateTime.now());
            footprintRepository.save(footprint);
        } else {
            Footprint footprint = new Footprint();
            footprint.setUser(user);
            footprint.setMovie(movie);
            footprint.setViewTime(LocalDateTime.now());
            footprintRepository.save(footprint);
        }
    }

    public Page<Footprint> getUserFootprints(String username, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "viewTime"));
        return footprintRepository.findByUsernameWithMovie(username, pageable);
    }

    public long countUserFootprints(String username) {
        return footprintRepository.countByUsername(username);
    }
}

package com.example.filmrcs.service;

import com.example.filmrcs.entity.Cinema;
import com.example.filmrcs.repository.CinemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CinemaService {
    private final CinemaRepository cinemaRepository;

    @Autowired
    public CinemaService(CinemaRepository cinemaRepository) {
        this.cinemaRepository = cinemaRepository;
    }

    public List<Cinema> getAllCinemas() {
        return cinemaRepository.findAll();
    }

    public Optional<Cinema> getCinemaById(Long id) {
        return cinemaRepository.findById(id);
    }

    public Cinema saveCinema(Cinema cinema) {
        return cinemaRepository.save(cinema);
    }

    public long countCinemas() {
        return cinemaRepository.count();
    }

    public void saveAllCinemas(List<Cinema> cinemas) {
        cinemaRepository.saveAll(cinemas);
    }
}

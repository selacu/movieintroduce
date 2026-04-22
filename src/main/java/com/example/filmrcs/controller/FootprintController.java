package com.example.filmrcs.controller;

import com.example.filmrcs.entity.Footprint;
import com.example.filmrcs.service.FootprintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class FootprintController {

    private final FootprintService footprintService;

    @Autowired
    public FootprintController(FootprintService footprintService) {
        this.footprintService = footprintService;
    }

    @GetMapping("/footprints")
    public String footprints(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        String username = userDetails.getUsername();
        Page<Footprint> footprintPage = footprintService.getUserFootprints(username, page, size);
        long totalCount = footprintService.countUserFootprints(username);
        
        model.addAttribute("footprints", footprintPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", footprintPage.getTotalPages());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("hasPrevious", page > 0);
        model.addAttribute("hasNext", page < footprintPage.getTotalPages() - 1);
        
        return "footprints";
    }
}

package org.testtask.tgads.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testtask.tgads.entity.AdsSet;
import org.testtask.tgads.repository.AdsSetRepository;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/r")
@RequiredArgsConstructor
public class RedirectController {

    private final AdsSetRepository adsSetRepository;

    @GetMapping("/{id}")
    public void trackClickAndRedirect(@PathVariable Long id, HttpServletResponse response) throws IOException {
        AdsSet adsSet = adsSetRepository.findById(id).orElse(null);
        
        if (adsSet == null || adsSet.getCtaUrl() == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Increment clicks
        // Using direct repo save for MVP simple tracking
        synchronized(this) { 
            // Minimal concurrency protection, ideally DB atomic increment
            adsSet.setClicks(adsSet.getClicks() + 1);
            adsSetRepository.save(adsSet);
        }
        
        log.info("Redirecting click for ad {} to {}", id, adsSet.getCtaUrl());
        response.sendRedirect(adsSet.getCtaUrl());
    }
}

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
        log.info("Incoming click request for Ad ID: {}", id);
        
        AdsSet adsSet = adsSetRepository.findById(id).orElse(null);
        
        if (adsSet == null || adsSet.getCtaUrl() == null) {
            log.warn("Ad not found or missing URL for ID: {}", id);
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Increment clicks safely
        synchronized(this) { 
            long currentClicks = adsSet.getClicks() != null ? adsSet.getClicks() : 0L;
            adsSet.setClicks(currentClicks + 1);
            adsSetRepository.save(adsSet);
            log.info("Click counted for Ad {}. Total clicks: {}", id, adsSet.getClicks());
        }
        
        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1.
        response.setHeader("Pragma", "no-cache"); // HTTP 1.0.
        response.setDateHeader("Expires", 0); // Proxies.

        log.info("Redirecting to: {}", adsSet.getCtaUrl());
        response.sendRedirect(adsSet.getCtaUrl());
    }
}

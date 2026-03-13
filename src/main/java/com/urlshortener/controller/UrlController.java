package com.urlshortener.controller;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class UrlController {

    private final UrlService urlService;
    private static final String BASE_URL = "http://localhost:8080/";

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortenResponse> shortenUrl(@RequestBody ShortenRequest request) {
        if (request.getUrl() == null || request.getUrl().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        String shortCode = urlService.shortenUrl(request.getUrl());
        ShortenResponse response = new ShortenResponse(BASE_URL + shortCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        UrlMapping urlMapping = urlService.getOriginalUrl(shortCode);
        if (urlMapping == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", urlMapping.getOriginalUrl())
                .build();
    }

    @GetMapping("/api/{shortCode}/stats")
    public ResponseEntity<Long> getStats(@PathVariable String shortCode) {
        Long clickCount = urlService.getClickCount(shortCode);
        if (clickCount == 0L) {
            // Check if the short code exists
            UrlMapping urlMapping = urlService.getOriginalUrl(shortCode);
            if (urlMapping == null) {
                return ResponseEntity.notFound().build();
            }
        }
        return ResponseEntity.ok(clickCount);
    }
}
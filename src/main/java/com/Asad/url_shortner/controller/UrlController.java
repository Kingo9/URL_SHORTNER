package com.Asad.url_shortner.controller;

import com.Asad.url_shortner.dto.ShortenUrlRequest;
import com.Asad.url_shortner.dto.ShortenUrlResponse;
import com.Asad.url_shortner.service.UrlShortnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class UrlController {

    @org.springframework.beans.factory.annotation.Value("${app.origin}")
    private String origin;
    private final UrlShortnerService urlShortnerService;

    public UrlController(UrlShortnerService urlShortnerService) {

        this.urlShortnerService = urlShortnerService;
    }

    @CrossOrigin(origins = "${FRONTEND_ORIGIN:http://localhost:8080}")
    @PostMapping("api/v1/url/shorten")
    public ResponseEntity<ShortenUrlResponse> shortenUrl(@Valid @RequestBody ShortenUrlRequest request) {

        String shortcode = urlShortnerService.shortenUrl(request.url());

        String fullShortUrl = origin + "/" + shortcode;

        ShortenUrlResponse response = new ShortenUrlResponse(fullShortUrl);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortcode:[a-zA-Z0-9]+}")
    public ResponseEntity<Void> redirect(@PathVariable String shortcode) {

        String originalUrl = urlShortnerService.getOgUrlAndIncrementClicks(shortcode);


        return ResponseEntity.status(HttpStatus.FOUND).header("Referrer-Policy", "no-referrer").location(URI.create(URI.create(originalUrl).toASCIIString())).build();
    }

}
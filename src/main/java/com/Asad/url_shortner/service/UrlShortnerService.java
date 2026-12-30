package com.Asad.url_shortner.service;

import com.Asad.url_shortner.Exception.UrlNotFoundException;
import com.Asad.url_shortner.Repository.UrlMappingRepository;
import com.Asad.url_shortner.model.UrlMapping;
import jakarta.transaction.Transactional;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UrlShortnerService {
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final SecureRandom random = new SecureRandom();
    private final UrlMappingRepository repository;
    private long minute;
    private int used;

    public UrlShortnerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    // Keep the single-instance demo bounded even when clients bypass the UI.
    private synchronized void reserve() {
        long now = System.currentTimeMillis() / 60000;
        if (minute != now) {
            minute = now;
            used = 0;
        }
        if (used >= 30 || repository.count() >= 10000) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        used++;
    }

    private boolean allowed(String value) {
        try {
            URI target = new URI(value);
            return "https".equalsIgnoreCase(target.getScheme())
                && ("example.com".equalsIgnoreCase(target.getRawAuthority())
                    || "asad-portfolio-ecru-two.vercel.app".equalsIgnoreCase(target.getRawAuthority()));
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    @Transactional
    public String shortenUrl(String value) {
        if (!allowed(value)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        reserve();
        UrlMapping link = new UrlMapping();
        link.setOg_URL(value);
        link.setCreation_time(LocalDateTime.now());
        // Random Base62 avoids reassigning sequential codes after ephemeral storage resets.
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 9; i++) code.append(ALPHABET.charAt(random.nextInt(62)));
        link.setShortcode(code.toString());
        return repository.save(link).getShortcode();
    }

    @Transactional
    public String getOgUrlAndIncrementClicks(String code) {
        UrlMapping link = repository.findByShortcode(code)
            .filter(row -> allowed(row.getOg_URL()))
            .orElseThrow(() -> new UrlNotFoundException("Link unavailable"));
        link.setClicks(link.getClicks() + 1);
        return link.getOg_URL();
    }
}

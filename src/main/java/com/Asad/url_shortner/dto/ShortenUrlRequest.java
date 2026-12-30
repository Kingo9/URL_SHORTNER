package com.Asad.url_shortner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShortenUrlRequest(@NotBlank @Size(max = 2048) String url) {}

package com.mailroso.controller;

import com.mailroso.dtos.CreateUrlRequest;
import com.mailroso.dtos.UrlMetadata;
import com.mailroso.model.UrlMapping;
import com.mailroso.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    @Value("${base.url}")
    private String baseUrl;

    @PostMapping("/api/urls")
    @Operation(summary = "Create short URL")
    public ResponseEntity<Map<String, String>> createShortUrl(@Valid @RequestBody CreateUrlRequest request) {
        UrlMapping mapping = urlService.createShortUrl(request.getLongUrl());
        System.out.println(mapping.toString());
        String shortUrl = baseUrl + "/r/" + mapping.getCode();
        return ResponseEntity.ok(Map.of("code", mapping.getCode(), "shortUrl", shortUrl));
    }

    @GetMapping("/r/{code}")
    public void redirect(@PathVariable String code, HttpServletResponse response) throws IOException {
        String longUrl = urlService.getLongUrlAndIncrement(code);
        response.sendRedirect(longUrl);
    }

    @GetMapping("/api/urls/{code}")
    @Operation(summary = "Get URL metadata")
    public ResponseEntity<UrlMetadata> getMetadata(@PathVariable String code) {
        return ResponseEntity.ok(urlService.getMetadata(code));
    }
}

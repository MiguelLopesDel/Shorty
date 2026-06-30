package com.miguell.shorty.controllers;

import com.miguell.shorty.dtos.CreateLinkRequest;
import com.miguell.shorty.dtos.CreateLinkResponse;
import com.miguell.shorty.dtos.LinkStatsResponse;
import com.miguell.shorty.entities.Link;
import com.miguell.shorty.services.LinkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/")
public class LinkController {

    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<CreateLinkResponse> createShortLink(@Valid @RequestBody CreateLinkRequest request) {
        Link shortLink = linkService.createShortLink(request.url());

        // Build the absolute short URL based on the incoming request's base path
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{shortCode}")
                .buildAndExpand(shortLink.getShortCode())
                .toUriString();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateLinkResponse(shortLink.getShortCode(), shortUrl, shortLink.getOriginalUrl()));
    }

    @GetMapping("/stats/{shortCode}")
    public ResponseEntity<LinkStatsResponse> stats(@PathVariable String shortCode) {
        Link link = linkService.getByShortCode(shortCode);
        return ResponseEntity.ok(new LinkStatsResponse(
                link.getShortCode(),
                link.getOriginalUrl(),
                link.getAccessCount(),
                link.getCreatedAt()));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = linkService.resolveAndCount(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}

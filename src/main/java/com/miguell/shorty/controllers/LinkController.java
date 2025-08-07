package com.miguell.shorty.controllers;

import com.miguell.shorty.dtos.CreateLinkRequest;
import com.miguell.shorty.entities.Link;
import com.miguell.shorty.services.LinkService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class LinkController {

    private final LinkService service;
    private final LinkService linkService;

    public LinkController(LinkService service, LinkService linkService) {
        this.service = service;
        this.linkService = linkService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<String> createShortLink(@RequestBody CreateLinkRequest request, HttpServletRequest servletRequest){
        Link shortLink = linkService.createShortLink(request.url());

//        servletRequest
    }
}

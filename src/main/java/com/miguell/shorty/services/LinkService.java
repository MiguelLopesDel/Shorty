package com.miguell.shorty.services;

import com.miguell.shorty.entities.Link;
import com.miguell.shorty.repositories.LinkRepository;
import jakarta.persistence.EntityNotFoundException;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

@Service
public class LinkService {

    private final LinkRepository linkRepository;

    public LinkService(LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
    }

    public Link createShortLink(String originalUrl) {
        String shortCode;

        do {
            shortCode = RandomStringUtils.insecure().nextAlphanumeric(8);
        } while (linkRepository.findByShortCode(shortCode).isPresent());

        Link link = new Link();
        link.setOriginalUrl(originalUrl);
        link.setShortCode(shortCode);
        return linkRepository.save(link);
    }

    public String getOriginalUrl(String shortCode) {
        return linkRepository.findByShortCode(shortCode).map(Link::getOriginalUrl).orElseThrow(() -> new EntityNotFoundException("Link não encontrado"));
    }
}

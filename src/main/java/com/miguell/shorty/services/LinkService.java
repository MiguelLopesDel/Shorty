package com.miguell.shorty.services;

import com.miguell.shorty.entities.Link;
import com.miguell.shorty.repositories.LinkRepository;
import jakarta.persistence.EntityNotFoundException;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LinkService {

    private static final int SHORT_CODE_LENGTH = 8;
    private static final int MAX_ATTEMPTS = 5;

    private final LinkRepository linkRepository;

    public LinkService(LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
    }

    public Link createShortLink(String originalUrl) {
        // Rely on the unique constraint instead of a check-then-insert: a concurrent
        // insert with the same code triggers a constraint violation, so we retry.
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Link link = new Link();
            link.setOriginalUrl(originalUrl);
            link.setShortCode(RandomStringUtils.insecure().nextAlphanumeric(SHORT_CODE_LENGTH));
            try {
                return linkRepository.saveAndFlush(link);
            } catch (DataIntegrityViolationException collision) {
                // Short code already taken; generate a new one and retry.
            }
        }
        throw new IllegalStateException("Could not generate a unique short code after " + MAX_ATTEMPTS + " attempts");
    }

    @Transactional
    public String resolveAndCount(String shortCode) {
        Link link = linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new EntityNotFoundException("Link não encontrado"));
        // Atomic DB-side increment: safe under concurrent redirects.
        linkRepository.incrementAccessCount(shortCode);
        return link.getOriginalUrl();
    }

    public Link getByShortCode(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new EntityNotFoundException("Link não encontrado"));
    }
}

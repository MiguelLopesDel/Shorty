package com.miguell.shorty.services;

import com.miguell.shorty.entities.Link;
import com.miguell.shorty.repositories.LinkRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LinkServiceTest {

    private final LinkRepository repository = mock(LinkRepository.class);
    private final LinkService service = new LinkService(repository);

    @Test
    void retriesOnShortCodeCollisionAndSucceeds() {
        // First attempt collides on the unique constraint, second one succeeds.
        when(repository.saveAndFlush(any(Link.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate short_code"))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Link result = service.createShortLink("https://example.com");

        assertThat(result).isNotNull();
        assertThat(result.getShortCode()).hasSize(8);
        verify(repository, times(2)).saveAndFlush(any(Link.class));
    }

    @Test
    void failsAfterMaxAttemptsWhenCollisionsPersist() {
        when(repository.saveAndFlush(any(Link.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate short_code"));

        assertThatThrownBy(() -> service.createShortLink("https://example.com"))
                .isInstanceOf(IllegalStateException.class);

        verify(repository, times(5)).saveAndFlush(any(Link.class));
    }

    @Test
    void resolveAndCountThrowsWhenMissing() {
        when(repository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolveAndCount("missing"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void resolveAndCountIncrementsAccessCount() {
        Link link = new Link();
        link.setOriginalUrl("https://example.com");
        link.setShortCode("abc12345");
        when(repository.findByShortCode("abc12345")).thenReturn(Optional.of(link));

        String url = service.resolveAndCount("abc12345");

        assertThat(url).isEqualTo("https://example.com");
        verify(repository).incrementAccessCount("abc12345");
    }
}

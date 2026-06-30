package com.miguell.shorty.dtos;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateLinkRequest(
        @NotBlank(message = "url is required")
        @URL(message = "url must be a valid URL")
        String url
) {
}

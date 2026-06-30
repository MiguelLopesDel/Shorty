package com.miguell.shorty.dtos;

import java.time.LocalDateTime;

public record LinkStatsResponse(
        String shortCode,
        String originalUrl,
        long accessCount,
        LocalDateTime createdAt
) {
}

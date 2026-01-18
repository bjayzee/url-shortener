package com.mailroso.dtos;

import java.time.Instant;

public record UrlMetadata(
        Instant createdAt,
        long hitCount
) {
}

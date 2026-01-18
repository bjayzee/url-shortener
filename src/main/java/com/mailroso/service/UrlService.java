package com.mailroso.service;

import com.mailroso.dtos.UrlMetadata;
import com.mailroso.model.UrlMapping;


public interface UrlService {
    UrlMapping createShortUrl(String longUrl);
    String getLongUrlAndIncrement(String code);
    UrlMetadata getMetadata(String code);
}

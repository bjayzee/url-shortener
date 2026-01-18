package com.mailroso.service;

import com.mailroso.dtos.UrlMetadata;
import com.mailroso.exception.InvalidUrlException;
import com.mailroso.exception.UrlNotFoundException;
import com.mailroso.model.UrlMapping;
import com.mailroso.repository.UrlMappingRepository;
import com.mailroso.util.CodeGenerator;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;


@Service
@Slf4j
@RequiredArgsConstructor
public class UrlServiceImplementation implements UrlService{

    private static final Pattern URL_PATTERN = Pattern.compile("^(https?|ftp)://[^ /$.?#].[^ ]*$");
    private static final int MAX_LENGTH = 2048;

    private final UrlMappingRepository repository;

    private final CodeGenerator codeGenerator;

    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public UrlMapping createShortUrl(String longUrl) {

        validateUrl(longUrl);

        Optional<UrlMapping> existing = repository.findByLongUrl(longUrl);
        if (existing.isPresent()) {
            return existing.get(); // Idempotent
        }

        String code = codeGenerator.generateCode(longUrl);
        log.info("Code generated: {}", code);
        while (repository.findByCode(code).isPresent()) {
            code = codeGenerator.generateRetryCode();
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setLongUrl(longUrl);
        mapping.setCode(code);
        mapping.setExpiresAt(Instant.now().plusSeconds(3600 * 24 * 30)); // 30 days

        return repository.save(mapping);
    }

    @Override
    @Transactional
    public String getLongUrlAndIncrement(String code) {
        UrlMapping url = repository.findByCode(code)
                .orElseThrow(() -> new UrlNotFoundException("Code not found: " + code));

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(Instant.now())) {
            throw new UrlNotFoundException("URL expired");
        }

        url.setHitCount(url.getHitCount() + 1);
        repository.save(url);

        meterRegistry.counter("shortener_redirect_total").increment();

        return url.getLongUrl();
    }

    @Transactional(readOnly = true)
    public UrlMetadata getMetadata(String code) {
        return repository.findByCode(code)
                .map(mapping -> new UrlMetadata(
                        mapping.getCreatedAt(),
                        mapping.getHitCount()
                ))
                .orElseThrow(() -> new UrlNotFoundException("Short code not found: " + code));
    }

    private void validateUrl(String url) {
        if (url == null || url.isBlank() || url.length() > MAX_LENGTH || !URL_PATTERN.matcher(url).matches()) {
            throw new InvalidUrlException("Invalid URL: " + url);
        }
    }
}

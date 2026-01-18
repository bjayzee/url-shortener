package com.mailroso;

import com.mailroso.exception.InvalidUrlException;
import com.mailroso.exception.UrlNotFoundException;
import com.mailroso.model.UrlMapping;
import com.mailroso.repository.UrlMappingRepository;
import com.mailroso.service.UrlService;
import com.mailroso.service.UrlServiceImplementation;
import com.mailroso.util.CodeGenerator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class UrlServiceTest {

    @Mock
    private UrlMappingRepository repository;

    @Mock
    private CodeGenerator codeGenerator;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    private UrlService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(meterRegistry.counter("shortener_redirect_total")).thenReturn(counter);
        service = new UrlServiceImplementation(repository, codeGenerator, meterRegistry);
    }

    @Test
    void testCreateShortUrlSuccess() {
        String url = "https://example.com";
        when(codeGenerator.generateCode(url)).thenReturn("abc123");
        when(repository.findByCode("abc123")).thenReturn(Optional.empty());
        when(repository.findByLongUrl(url)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UrlMapping result = service.createShortUrl(url);

        assertEquals("abc123", result.getCode());
        assertEquals(url, result.getLongUrl());
    }

    @Test
    void testCreateShortUrlIdempotent() {
        String url = "https://example.com";
        UrlMapping existing = new UrlMapping();
        existing.setCode("abc123");

        when(repository.findByLongUrl(url)).thenReturn(Optional.of(existing));

        UrlMapping result = service.createShortUrl(url);

        assertEquals("abc123", result.getCode());
        verify(repository, never()).save(any());
    }

    @Test
    void testCreateShortUrlInvalid() {
        assertThrows(InvalidUrlException.class,
                () -> service.createShortUrl("invalid"));
    }

    @Test
    void testGetLongUrlAndIncrement() {
        String code = "abc123";
        UrlMapping mapping = new UrlMapping();
        mapping.setLongUrl("https://example.com");
        mapping.setHitCount(0);

        when(repository.findByCode(code)).thenReturn(Optional.of(mapping));
        when(repository.save(any())).thenReturn(mapping);

        String result = service.getLongUrlAndIncrement(code);

        assertEquals("https://example.com", result);
        assertEquals(1, mapping.getHitCount());
        verify(counter).increment();
    }

    @Test
    void testGetLongUrlNotFound() {
        when(repository.findByCode("invalid")).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class,
                () -> service.getLongUrlAndIncrement("invalid"));
    }
}

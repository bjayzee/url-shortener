package com.mailroso;

import com.mailroso.controller.UrlController;
import com.mailroso.dtos.UrlMetadata;
import com.mailroso.exception.UrlNotFoundException;
import com.mailroso.model.UrlMapping;
import com.mailroso.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlController.class)
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlService urlService;

    @Test
    void testCreateShortUrl() throws Exception {
        UrlMapping mapping = new UrlMapping();
        mapping.setCode("abc123");

        when(urlService.createShortUrl(any())).thenReturn(mapping);

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "longUrl": "https://example.com" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("abc123"));
    }

    @Test
    void testCreateShortUrlInvalid() throws Exception {
        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "longUrl": "invalid" }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRedirectValid() throws Exception {
        when(urlService.getLongUrlAndIncrement("abc123"))
                .thenReturn("https://example.com");

        mockMvc.perform(get("/r/abc123"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("https://example.com"));
    }

    @Test
    void testRedirectInvalid() throws Exception {
        when(urlService.getLongUrlAndIncrement("invalid"))
                .thenThrow(new UrlNotFoundException("Not found"));

        mockMvc.perform(get("/r/invalid"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetMetadata() throws Exception {
        UrlMetadata metadata =
                new UrlMetadata(Instant.now(), 5);

        when(urlService.getMetadata("abc123"))
                .thenReturn(metadata);

        mockMvc.perform(get("/api/urls/abc123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hitCount").value(5));
    }
}

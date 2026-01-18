package com.mailroso.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "rate-limit.post-urls")
public class RateLimitProperties {

    private int capacity;
    private int refill;
    private Duration window;

}

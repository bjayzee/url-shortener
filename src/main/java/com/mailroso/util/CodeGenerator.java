package com.mailroso.util;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class CodeGenerator {

    private static final int CODE_LENGTH = 6;
    private static final Base62 BASE62 = new Base62();

    public String generateCode(String longUrl) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(longUrl.getBytes(StandardCharsets.UTF_8));
            return BASE62.encode(hash, CODE_LENGTH);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public String generateRetryCode() {
        byte[] random = new byte[8];
        ThreadLocalRandom.current().nextBytes(random);
        return BASE62.encode(random, CODE_LENGTH);
    }}

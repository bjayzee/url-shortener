package com.mailroso;

import com.mailroso.util.CodeGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CodeGeneratorServiceTest {

    private final CodeGenerator service = new CodeGenerator();

    @Test
    void testGenerateCodeDeterministic() {
        String url = "https://example.com";
        String code1 = service.generateCode(url);
        String code2 = service.generateCode(url);
        assertEquals(code1, code2);
        assertTrue(code1.length() <= 6);
        assertTrue(code1.matches("[a-zA-Z0-9]+"));
    }

    @Test
    void testGenerateRetryCode() {
        String retry = service.generateRetryCode();
        assertEquals(6, retry.length());
    }
}

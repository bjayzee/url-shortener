package com.mailroso.util;


import java.math.BigInteger;

public class Base62 {

    private static final String ALPHABET =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final BigInteger BASE =
            BigInteger.valueOf(ALPHABET.length());

    public String encode(byte[] input, int length) {
        BigInteger value = new BigInteger(1, input);
        StringBuilder sb = new StringBuilder();

        while (value.compareTo(BigInteger.ZERO) > 0 && sb.length() < length) {
            BigInteger[] divRem = value.divideAndRemainder(BASE);
            sb.append(ALPHABET.charAt(divRem[1].intValue()));
            value = divRem[0];
        }

        while (sb.length() < length) {
            sb.append(ALPHABET.charAt(0)); // pad deterministically
        }

        return sb.reverse().toString();
    }
}

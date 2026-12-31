package com.samplebank.card;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** For synthetic classroom data only. Never use this project to handle a real payment PIN. */
final class Pins {
    private static final SecureRandom RANDOM = new SecureRandom();
    private Pins() {}

    static String temporary() {
        return Integer.toString(1000 + RANDOM.nextInt(9000));
    }

    static String verifier(String pin) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        var base64 = Base64.getEncoder();
        return base64.encodeToString(salt) + ":" + base64.encodeToString(derive(pin, salt));
    }

    static boolean matches(String pin, String verifier) {
        var parts = verifier.split(":");
        var base64 = Base64.getDecoder();
        return MessageDigest.isEqual(base64.decode(parts[1]), derive(pin, base64.decode(parts[0])));
    }

    private static byte[] derive(String pin, byte[] salt) {
        var spec = new PBEKeySpec(pin.toCharArray(), salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PIN verifier unavailable", ex);
        } finally {
            spec.clearPassword();
        }
    }
}

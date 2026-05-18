package com.toltect.hotelplatform.identity.access.application.service;

import org.apache.commons.codec.binary.Base32;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.time.Instant;

@Service
public class TotpRfc6238Service {
    private static final int DEFAULT_DIGITS = 6;
    private static final int DEFAULT_PERIOD_SECONDS = 30;
    private static final String HMAC_ALGO = "HmacSHA1";
    private final SecureRandom secureRandom = new SecureRandom();
    private final Base32 base32 = new Base32();

    public String generateSecret() {
        byte[] bytes = new byte[20];
        secureRandom.nextBytes(bytes);
        return base32.encodeToString(bytes).replace("=", "");
    }

    public boolean verifyCode(String secret, String code) {
        if (code == null || code.length() != DEFAULT_DIGITS) return false;
        long currentWindow = Instant.now().getEpochSecond() / DEFAULT_PERIOD_SECONDS;
        for (long offset = -1; offset <= 1; offset++) {
            if (generateCode(secret, currentWindow + offset).equals(code)) {
                return true;
            }
        }
        return false;
    }

    public String generateCode(String secret, long timeWindow) {
        try {
            byte[] decoded = base32.decode(secret);
            ByteBuffer buffer = ByteBuffer.allocate(8).putLong(timeWindow);
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(decoded, HMAC_ALGO));
            byte[] hash = mac.doFinal(buffer.array());
            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            int otp = binary % (int) Math.pow(10, DEFAULT_DIGITS);
            return String.format("%0" + DEFAULT_DIGITS + "d", otp);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate TOTP code", ex);
        }
    }

    public String buildOtpAuthUri(String issuer, String accountName, String secret) {
        return "otpauth://totp/" + issuer + ":" + accountName + "?secret=" + secret + "&issuer=" + issuer + "&algorithm=SHA1&digits=6&period=30";
    }
}

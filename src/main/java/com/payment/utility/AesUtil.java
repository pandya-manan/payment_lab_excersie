package com.payment.utility;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class AesUtil {
    @Value("${app.aes.secret}")
    private String secret;

    private SecretKeySpec keySpec;
    private final SecureRandom secureRandom = new SecureRandom();

    @PostConstruct
    public void init(){
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        // Ensure 16/24/32 bytes; for simplicity we use first 16/32 bytes
        if (keyBytes.length < 16) throw new IllegalArgumentException("AES secret too short");
        byte[] use = new byte[32];
        System.arraycopy(keyBytes, 0, use, 0, Math.min(keyBytes.length, 32));
        keySpec = new SecretKeySpec(use, "AES");
    }

    public String encrypt(String plain) throws Exception {
        byte[] iv = new byte[12];
        secureRandom.nextBytes(iv);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, keySpec, spec);
        byte[] cipherText = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(cipherText);
    }

    public String decrypt(String payload) throws Exception {
        String[] parts = payload.split(":");
        byte[] iv = Base64.getDecoder().decode(parts[0]);
        byte[] ct = Base64.getDecoder().decode(parts[1]);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, keySpec, spec);
        byte[] plain = c.doFinal(ct);
        return new String(plain, StandardCharsets.UTF_8);
    }
}

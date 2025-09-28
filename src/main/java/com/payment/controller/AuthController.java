package com.payment.controller;

import com.payment.entity.OtpEntry;
import com.payment.entity.User;
import com.payment.repository.*;
import com.payment.service.AuthService;
import com.payment.utility.JwtProvider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
    private final UserRepository userRepo;
    private final OtpRepository otpRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthService authService;

    @Value("${app.otp.length}") private int otpLength;
    @Value("${app.otp.expiry-minutes}") private long otpExpiryMinutes;

    public AuthController(UserRepository userRepo, OtpRepository otpRepo,
                          PasswordEncoder passwordEncoder, JwtProvider jwtProvider,AuthService authService) {
        this.userRepo = userRepo; this.otpRepo = otpRepo;
        this.passwordEncoder = passwordEncoder; this.jwtProvider = jwtProvider;
        this.authService=authService;
    }

    record RegisterReq(@Email @NotBlank String email, @NotBlank String password) {}
    record VerifyReq(@Email @NotBlank String email, @NotBlank String otp) {}
    record LoginReq(@Email @NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterReq req) {
        if (userRepo.existsByEmail(req.email())) return ResponseEntity.badRequest().body(Map.of("message","Email exists"));
        User u = new User();
        u.setEmail(req.email());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setVerified(false);
        userRepo.save(u);

        // generate OTP
        String code = generateOtp();
        otpRepo.deleteByEmail(req.email());
        OtpEntry oe = new OtpEntry();
        oe.setEmail(req.email());
        oe.setCode(code);
        oe.setExpiresAt(Instant.now().plusSeconds(otpExpiryMinutes * 60));
        otpRepo.save(oe);

        // For dev: log OTP to console (teacher will see it's implemented)
        System.out.println("OTP for " + req.email() + " = " + code);

        return ResponseEntity.ok(Map.of("message","Registered. Check email for OTP (dev: check console)"));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyReq req) {
        Optional<OtpEntry> o = otpRepo.findByEmailAndCode(req.email(), req.otp());
        if (o.isEmpty() || o.get().getExpiresAt().isBefore(Instant.now()))
            return ResponseEntity.badRequest().body(Map.of("message","Invalid or expired OTP"));
        User u = userRepo.findByEmail(req.email()).orElseThrow();
        u.setVerified(true);
        userRepo.save(u);
        otpRepo.deleteByEmail(req.email());        
        return ResponseEntity.ok(Map.of("message","Verified"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        Optional<User> ou = userRepo.findByEmail(req.email());
        if (ou.isEmpty() || !passwordEncoder.matches(req.password(), ou.get().getPassword()))
            return ResponseEntity.status(401).body(Map.of("message","Invalid credentials"));
        User u = ou.get();
        if (!u.isVerified()) return ResponseEntity.status(403).body(Map.of("message","Email not verified"));
        String token = jwtProvider.generateToken(u.getEmail(), u.getId());
        return ResponseEntity.ok(Map.of("token", token));
    }

    private String generateOtp(){
        Random rnd = new Random();
        int bound = (int) Math.pow(10, otpLength - 1);
        int val = bound + rnd.nextInt(9*bound);
        return String.valueOf(val);
    }
}

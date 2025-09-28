package com.payment.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.payment.entity.OtpEntry;
import com.payment.repository.OtpRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthService {
    private final OtpRepository otpRepository;

    public AuthService(OtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional
    public void verifyOtp(String email, String otp) {
        // check OTP
    	Optional<OtpEntry> otpEntity=otpRepository.findByEmailAndCode(email,otp);

        if (!otpEntity.get().getCode().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        // delete OTP after success
        otpRepository.deleteByEmail(email);
    }
}

package com.payment.controller;
import com.payment.entity.*;
import com.payment.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRecordRepository payRepo;
    private final UserRepository userRepo;

    public PaymentController(PaymentRecordRepository payRepo, UserRepository userRepo){
        this.payRepo = payRepo; this.userRepo = userRepo;
    }

    @PostMapping("/upi/start")
    public ResponseEntity<?> start(@RequestParam Double amount, Authentication auth){
        User user = (User) auth.getPrincipal();
        PaymentRecord p = new PaymentRecord();
        p.setUserId(user.getId());
        p.setAmount(amount);
        p.setMethod("UPI");
        p.setStatus("PENDING");
        payRepo.save(p);
        // return page to redirect user to fake UPI page
        return ResponseEntity.ok(Map.of("paymentId", p.getId(), "upiPage", "/upi.html?paymentId=" + p.getId()));
    }

    @PostMapping("/upi/confirm")
    public ResponseEntity<?> confirm(@RequestParam Long paymentId, @RequestParam String upiId){
        PaymentRecord p = payRepo.findById(paymentId).orElseThrow();
        p.setStatus("SUCCESS");
        p.setUpiId(upiId);
        payRepo.save(p);
        User u = userRepo.findById(p.getUserId()).orElseThrow();
        u.setPremium(true);
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("message","UPI Payment successful, premium activated"));
    }
}

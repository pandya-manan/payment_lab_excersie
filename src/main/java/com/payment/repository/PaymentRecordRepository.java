package com.payment.repository;
import com.payment.entity.PaymentRecord;
import com.payment.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {}

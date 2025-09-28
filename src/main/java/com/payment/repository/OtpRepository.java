package com.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.payment.entity.*;

import jakarta.transaction.Transactional;

@Repository
public interface OtpRepository extends JpaRepository<OtpEntry,Long>{

	Optional<OtpEntry> findByEmailAndCode(String email, String code);
	
	@Transactional
    void deleteByEmail(String email);
}

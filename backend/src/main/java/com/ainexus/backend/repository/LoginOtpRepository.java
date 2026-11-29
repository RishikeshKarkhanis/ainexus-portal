package com.ainexus.backend.repository;

import com.ainexus.backend.entity.LoginOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LoginOtpRepository
        extends JpaRepository<LoginOtp, UUID> {

    Optional<LoginOtp> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}

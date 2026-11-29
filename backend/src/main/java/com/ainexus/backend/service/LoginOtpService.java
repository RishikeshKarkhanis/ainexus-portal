package com.ainexus.backend.service;

import com.ainexus.backend.entity.LoginOtp;
import com.ainexus.backend.entity.User;
import com.ainexus.backend.repository.LoginOtpRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginOtpService {

    private final LoginOtpRepository loginOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

    public void generateAndSendOtp(User user) {

        UUID userId = user.getUserId();

        LocalDateTime now = LocalDateTime.now();

        var existingOtp = loginOtpRepository.findByUserId(userId);

        if (existingOtp.isPresent()) {

            LoginOtp previousOtp = existingOtp.get();

            if (previousOtp.getCreatedAt() != null &&
                    previousOtp.getCreatedAt()
                            .plusSeconds(RESEND_COOLDOWN_SECONDS)
                            .isAfter(now)) {

                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Please wait before requesting another OTP."
                );
            }

            loginOtpRepository.delete(previousOtp);
        }

        // Generate a cryptographically secure 6-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        LoginOtp loginOtp = new LoginOtp();

        loginOtp.setUserId(userId);
        loginOtp.setOtpHash(passwordEncoder.encode(otp));
        loginOtp.setExpiresAt(
                now.plusMinutes(OTP_EXPIRY_MINUTES)
        );
        loginOtp.setAttempts(0);

        loginOtpRepository.save(loginOtp);

        // Send OTP to the registered email
        try {
            emailService.sendLoginOtp(user.getEmail(), otp);
        } catch (RuntimeException exception) {
            loginOtpRepository.deleteByUserId(userId);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to send login OTP. Please try again."
            );
        }
    }

    public void verifyOtp(UUID userId, String submittedOtp) {

        LoginOtp loginOtp = loginOtpRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired OTP."
                ));

        // Check expiry
        if (loginOtp.getExpiresAt().isBefore(LocalDateTime.now())) {

            loginOtpRepository.delete(loginOtp);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "OTP has expired. Please request a new one."
            );
        }

        // Check attempt limit
        if (loginOtp.getAttempts() >= MAX_ATTEMPTS) {

            loginOtpRepository.delete(loginOtp);

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Maximum OTP attempts exceeded. Please login again."
            );
        }

        // Verify OTP hash
        if (!passwordEncoder.matches(
                submittedOtp,
                loginOtp.getOtpHash()
        )) {

            loginOtp.setAttempts(loginOtp.getAttempts() + 1);

            loginOtpRepository.save(loginOtp);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Incorrect OTP."
            );
        }

        // OTP successfully verified
        loginOtpRepository.delete(loginOtp);
    }
}

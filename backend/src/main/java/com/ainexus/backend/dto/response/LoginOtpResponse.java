package com.ainexus.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginOtpResponse {

    private String email;
    private String message;
    private int expiresInSeconds;
}

package com.nexuscore.auth.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerificationEmailCommand {
    private String email;
    private String firstName;
    private String verificationToken;
    private Integer verificationExpiryMinutes;
}

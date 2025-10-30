package com.nexuscore.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for registering new users via public API.
 *
 * @author Stephano
 * @version 1.1
 * @since 2025-09-23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Data for registering a new user")
public class PublicUserRegisterRequestDto {

    @Schema(
            description = "Unique username in the system",
            example = "johndoe",
            required = true,
            minLength = 3,
            maxLength = 50
    )
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @JsonProperty("username")
    private String username;

    @Schema(
            description = "User email address",
            example = "john.doe@example.com",
            required = true,
            maxLength = 255
    )
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @JsonProperty("email")
    private String email;

    @Schema(
            description = "User password (minimum 8 characters if provided)",
            required = false,
            minLength = 8,
            maxLength = 100
    )
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @JsonProperty(value = "password", access = Access.WRITE_ONLY)
    private String password;

    @Schema(
            description = "Password confirmation (must match password if provided)",
            required = false,
            minLength = 8,
            maxLength = 100
    )
    @Size(min = 8, max = 100, message = "Password confirmation must be between 8 and 100 characters")
    @JsonProperty(value = "passwordConfirmation", access = Access.WRITE_ONLY)
    private String passwordConfirmation;

    @Schema(
            description = "User first name(s)",
            example = "John",
            required = true,
            maxLength = 100
    )
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    @JsonProperty("firstName")
    private String firstName;

    @Schema(
            description = "User last name(s)",
            example = "Doe",
            required = true,
            maxLength = 100
    )
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    @JsonProperty("lastName")
    private String lastName;

    @Schema(
            description = "Document type",
            example = "CC",
            maxLength = 20
    )
    @Size(max = 20, message = "Document type cannot exceed 20 characters")
    @JsonProperty("documentType")
    private String documentType;

    @Schema(
            description = "Document number",
            example = "1098765432",
            maxLength = 30
    )
    @Size(max = 30, message = "Document number cannot exceed 30 characters")
    @JsonProperty("documentNumber")
    private String documentNumber;

    @Schema(
            description = "Phone",
            example = "+52-XXX-XXX-XXXX",
            maxLength = 50
    )
    @Size(max = 50, message = "Phone cannot exceed 50 characters")
    @JsonProperty("phone")
    private String phone;

    @Schema(
            description = "Mobile phone",
            example = "+52-XXX-XXX-XXXX",
            maxLength = 50
    )
    @Size(max = 50, message = "Mobile phone cannot exceed 50 characters")
    @JsonProperty("mobilePhone")
    private String mobilePhone;

    @Schema(
            description = "Date of birth",
            example = "1999-12-31"
    )
    @JsonProperty("dateOfBirth")
    private LocalDate dateOfBirth;

    @Schema(
            description = "Gender",
            example = "M",
            maxLength = 20
    )
    @Size(max = 20, message = "Gender cannot exceed 20 characters")
    @JsonProperty("gender")
    private String gender;

    @Schema(
            description = "Campus ID",
            example = "UUID"
    )
    @NotNull()
    @JsonProperty("campusId")
    private UUID campusId;

    @AssertTrue(message = "Password and confirmation must match")
    @Schema(hidden = true)
    public boolean isPasswordMatching() {
        if (password == null && passwordConfirmation == null) {
            return true;
        }
        
        if (password == null || passwordConfirmation == null) {
            return false;
        }
        
        return password.equals(passwordConfirmation);
    }
}

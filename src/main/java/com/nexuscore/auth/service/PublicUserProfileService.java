package com.nexuscore.auth.service;

import com.nexuscore.academic.model.PersonEntity;
import com.nexuscore.academic.repository.PersonRepository;
import com.nexuscore.auth.dto.PublicAuthRequestDTOs;
import com.nexuscore.auth.exception.InvalidUserException;
import com.nexuscore.auth.model.UserEntity;
import com.nexuscore.auth.repository.UserRepository;
import com.nexuscore.auth.security.JwtUtil;
import com.nexuscore.common.util.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PublicUserProfileService {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final JwtUtil jwtUtil;

    @Transactional
    public PublicAuthRequestDTOs.UserProfile getUserProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String token = (String) authentication.getCredentials();
            String username = jwtUtil.getUsernameFromToken(token);
            UUID tenantId = TenantContext.getTenantId();

            UserEntity user = userRepository.findByTenantIdAndUsername(tenantId, username)
                    .orElseThrow(() -> new InvalidUserException("Usuario no encontrado"));

            PersonEntity person = personRepository.findByUserId(user.getId());

            return buildUserProfile(user, person);

        } catch (Exception e) {
            log.error("Get profile error", e);
            throw new InvalidUserException("Error al obtener el perfil");
        }
    }

    @Transactional
    public PublicAuthRequestDTOs.UserProfile updateUserProfile(PublicAuthRequestDTOs.UpdateProfileRequest request) {
        try {
            UUID tenantId = TenantContext.getTenantId();

            UserEntity user = userRepository.findByTenantIdAndEmail(tenantId, request.getUserEmail())
                    .orElseThrow(() -> new InvalidUserException("Usuario no encontrado"));

            PersonEntity person = personRepository.findByUserId(user.getId());

            if (request.getFirstName() != null) {
                user.setFirstName(request.getFirstName());
            }
            if (request.getLastName() != null) {
                user.setLastName(request.getLastName());
            }

            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            if (person != null) {
                if (request.getFirstName() != null) {
                    person.setFirstName(request.getFirstName());
                }
                if (request.getLastName() != null) {
                    person.setLastName(request.getLastName());
                }
                if (request.getPhone() != null) {
                    person.setPhone(request.getPhone());
                }
                if (request.getMobilePhone() != null) {
                    person.setMobilePhone(request.getMobilePhone());
                }
                if (request.getDateOfBirth() != null) {
                    person.setDateOfBirth(request.getDateOfBirth());
                }
                if (request.getGender() != null) {
                    person.setGender(request.getGender());
                }
                if (request.getProfilePhotoUrl() != null) {
                    person.setProfilePhotoUrl(request.getProfilePhotoUrl());
                }

                person.setFullName(user.getFirstName() + " " + user.getLastName());
                person.setUpdatedAt(LocalDateTime.now());
                person.setUpdatedBy(user.getId());
                personRepository.save(person);
            }

            log.info("Profile updated for user: {}", user.getUsername());

            return buildUserProfile(user, person);

        } catch (Exception e) {
            log.error("Update profile error", e);
            throw new InvalidUserException("Error al actualizar el perfil");
        }
    }

    private PublicAuthRequestDTOs.UserProfile buildUserProfile(UserEntity user, PersonEntity person) {
        PublicAuthRequestDTOs.UserProfile.UserProfileBuilder builder = PublicAuthRequestDTOs.UserProfile.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .emailVerified(user.getEmailVerified())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)
                .lastLoginAt(user.getLastLogin() != null ? user.getLastLogin().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);

        if (person != null) {
            builder
                    .fullName(person.getFullName())
                    .documentType(person.getDocumentType())
                    .documentNumber(person.getDocumentNumber())
                    .phone(person.getPhone())
                    .mobilePhone(person.getMobilePhone())
                    .dateOfBirth(person.getDateOfBirth())
                    .gender(person.getGender())
                    .profilePhotoUrl(person.getProfilePhotoUrl());
        }

        return builder.build();
    }
}

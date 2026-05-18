package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import com.toltect.hotelplatform.platform.core.domain.model.Gender;
import com.toltect.hotelplatform.platform.core.domain.model.IdentityDocumentType;
import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "platform_user", schema = "platform", uniqueConstraints = {
        @UniqueConstraint(name = "uk_platform_user_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_platform_user_identity", columnNames = {"identity_document_type", "identity_document_number", "nationality_code"})
})
public class PlatformUserJpaEntity extends PlatformAuditableEntity {

    @Id
    private UUID id;

    @Column(name = "first_name", nullable = false, length = 120)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 120)
    private String lastName;
    @Column(nullable = false, length = 180)
    private String email;
    @Column(name = "phone_number", nullable = false, length = 40)
    private String phoneNumber;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(name = "identity_document_type", nullable = false, length = 20)
    private IdentityDocumentType identityDocumentType;
    @Column(name = "identity_document_number", nullable = false, length = 80)
    private String identityDocumentNumber;
    @Column(name = "nationality_code", nullable = false, length = 2)
    private String nationalityCode;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;
    @Column(name = "professional_activity", nullable = false, length = 150)
    private String professionalActivity;
    @Column(name = "email_verified_at")
    private OffsetDateTime emailVerifiedAt;
    @Column(name = "phone_verified_at")
    private OffsetDateTime phoneVerifiedAt;
    @Column(name = "mfa_enabled", nullable = false)
    private boolean mfaEnabled;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;
    @Column(name = "last_login_at")
    private OffsetDateTime lastLoginAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public IdentityDocumentType getIdentityDocumentType() { return identityDocumentType; }
    public void setIdentityDocumentType(IdentityDocumentType identityDocumentType) { this.identityDocumentType = identityDocumentType; }
    public String getIdentityDocumentNumber() { return identityDocumentNumber; }
    public void setIdentityDocumentNumber(String identityDocumentNumber) { this.identityDocumentNumber = identityDocumentNumber; }
    public String getNationalityCode() { return nationalityCode; }
    public void setNationalityCode(String nationalityCode) { this.nationalityCode = nationalityCode; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getProfessionalActivity() { return professionalActivity; }
    public void setProfessionalActivity(String professionalActivity) { this.professionalActivity = professionalActivity; }
    public OffsetDateTime getEmailVerifiedAt() { return emailVerifiedAt; }
    public void setEmailVerifiedAt(OffsetDateTime emailVerifiedAt) { this.emailVerifiedAt = emailVerifiedAt; }
    public OffsetDateTime getPhoneVerifiedAt() { return phoneVerifiedAt; }
    public void setPhoneVerifiedAt(OffsetDateTime phoneVerifiedAt) { this.phoneVerifiedAt = phoneVerifiedAt; }
    public boolean isMfaEnabled() { return mfaEnabled; }
    public void setMfaEnabled(boolean mfaEnabled) { this.mfaEnabled = mfaEnabled; }
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    public OffsetDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(OffsetDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}

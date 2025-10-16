package com.attendance.models;

import java.time.LocalDateTime;

/**
 * Represents a verification code used for email verification.
 */
public class VerificationCode {

    /**
     * Primary key ID for the verification code.
     */
    private int id;

    /**
     * Email address associated with the verification code.
     */
    private String email;

    /**
     * OTP (One-Time Password) used for verification.
     */
    private String otp;

    /**
     * Expiration date and time of the OTP.
     */
    private LocalDateTime expiryDate;

    /**
     * Default constructor.
     */
    public VerificationCode() {
        // Default constructor
    }

    /**
     * Constructor with parameters.
     * @param id The ID of the verification code.
     * @param email The email address associated with the verification code.
     * @param otp The OTP (One-Time Password) for verification.
     * @param expiryDate The expiration date and time of the OTP.
     */
    public VerificationCode(int id, String email, String otp, LocalDateTime expiryDate) {
        this.id = id;
        this.email = email;
        this.otp = otp;
        this.expiryDate = expiryDate;
    }

    /**
     * Retrieves the ID of the verification code.
     * @return The ID of the verification code.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the ID of the verification code.
     * @param id The ID of the verification code.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retrieves the email address associated with the verification code.
     * @return The email address associated with the verification code.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address associated with the verification code.
     * @param email The email address associated with the verification code.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retrieves the OTP (One-Time Password) for verification.
     * @return The OTP (One-Time Password) for verification.
     */
    public String getOtp() {
        return otp;
    }

    /**
     * Sets the OTP (One-Time Password) for verification.
     * @param otp The OTP (One-Time Password) for verification.
     */
    public void setOtp(String otp) {
        this.otp = otp;
    }

    /**
     * Retrieves the expiration date and time of the OTP.
     * @return The expiration date and time of the OTP.
     */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the expiration date and time of the OTP.
     * @param expiryDate The expiration date and time of the OTP.
     */
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Returns a string representation of the VerificationCode object.
     * @return String representation of the VerificationCode object.
     */
    @Override
    public String toString() {
        return "VerificationCode{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", otp='" + otp + '\'' +
                ", expiryDate=" + expiryDate +
                '}';
    }
}

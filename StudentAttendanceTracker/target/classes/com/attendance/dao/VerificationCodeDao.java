package com.attendance.dao;

import com.attendance.models.VerificationCode;

public interface VerificationCodeDao {

    /**
     * Creates a new verification code entry in the database.
     * @param verificationCode The verification code object to create.
     * @return true on success, false otherwise
     */
    public abstract boolean create(VerificationCode verificationCode);

    /**
     * Retrieves a verification code by its ID from the database.
     * @param id The ID of the verification code to retrieve.
     * @return An Optional containing the verification code if found, empty otherwise.
     */
    public abstract VerificationCode getById(int id);

    /**
     * Retrieves a verification code by email from the database.
     * @param email The email address associated with the verification code to retrieve.
     * @return An Optional containing the verification code if found, empty otherwise.
     */
    public abstract VerificationCode getByEmail(String email);
}

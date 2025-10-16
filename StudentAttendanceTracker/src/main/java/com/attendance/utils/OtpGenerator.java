package com.attendance.utils;

import java.security.SecureRandom;

/**
 * Utility class for generating One-Time Passwords (OTP) securely.
 */
public class OtpGenerator {

    // Characters allowed in the OTP
    private static final String DIGITS = "0123456789";

    // SecureRandom instance for strong random number generation
    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates a secure numeric OTP of the specified length.
     *
     * @param otpLength the desired length of the OTP
     * @return a randomly generated OTP as a string
     * @throws IllegalArgumentException if otpLength is less than or equal to 0
     */
    public static String generateOtp(int otpLength) {
        if (otpLength <= 0) {
            throw new IllegalArgumentException("OTP length must be greater than 0");
        }

        StringBuilder otp = new StringBuilder(otpLength);
        for (int i = 0; i < otpLength; i++) {
            int index = random.nextInt(DIGITS.length());
            otp.append(DIGITS.charAt(index));
        }
        return otp.toString();
    }
}

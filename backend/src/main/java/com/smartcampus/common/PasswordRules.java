package com.smartcampus.common;

public final class PasswordRules {
    private PasswordRules() {}
    /** 8+ chars, at least one letter and one digit. */
    public static final String PATTERN = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$";
    public static final String MESSAGE = "Password needs 8+ characters with letters and numbers";
}

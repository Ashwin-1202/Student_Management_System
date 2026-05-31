package com.sms.utils;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

// ════════════════════════════════════════════════════════════════════════════
// ValidationUtil — input validation helpers
// ════════════════════════════════════════════════════════════════════════════
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern ZIP_PATTERN   =
        Pattern.compile("^\\d{6}$");

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidZip(String zip) {
        return zip != null && ZIP_PATTERN.matcher(zip.trim()).matches();
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** Highlight a component red if invalid, reset otherwise. */
    public static void markValid(JComponent comp, boolean valid) {
        comp.setBackground(valid ? UITheme.FIELD_BG : new Color(255, 220, 220));
    }

    /** Show a styled error dialog. */
    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }

    /** Show a styled success dialog. */
    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Confirm dialog — returns true if user clicks Yes. */
    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

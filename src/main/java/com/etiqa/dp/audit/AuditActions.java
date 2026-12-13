package com.etiqa.dp.audit;

import java.util.Map;

/**
 * Human-readable labels for audit action codes, used by the activity and audit log pages:
 *   th:text="${T(com.etiqa.dp.audit.AuditActions).label(a.action)}"
 * Modules add their own codes here; an unknown code is shown in sentence case.
 */
public final class AuditActions {

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("REGISTERED", "Registered"),
            Map.entry("LOGGED_IN", "Logged in"),
            Map.entry("PROFILE_UPDATED", "Updated profile"),
            Map.entry("PASSWORD_CHANGED", "Changed password"),
            Map.entry("STAFF_CREATED", "Created staff account"),
            Map.entry("ROLE_CHANGED", "Changed role"),
            Map.entry("USER_DEACTIVATED", "Deactivated user"),
            Map.entry("USER_REACTIVATED", "Reactivated user"),
            Map.entry("PRODUCT_CREATED", "Added product"),
            Map.entry("PRODUCT_UPDATED", "Edited product"),
            Map.entry("PRODUCT_DEACTIVATED", "Deactivated product"),
            Map.entry("PRODUCT_REACTIVATED", "Reactivated product"));

    private AuditActions() {}

    public static String label(String code) {
        if (code == null) return "";
        String known = LABELS.get(code);
        if (known != null) return known;
        String words = code.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}

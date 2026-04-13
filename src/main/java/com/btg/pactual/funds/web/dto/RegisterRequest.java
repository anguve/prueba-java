package com.btg.pactual.funds.web.dto;

import com.btg.pactual.funds.domain.NotificationPreference;
import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 128) String password,
        @NotNull @JsonAlias({"notification_preference", "preferenciaNotificacion"})
                NotificationPreference notificationPreference,
        @JsonAlias({"phone", "telefono", "phone_e164"})
                @Size(max = 20)
                String phoneE164) {

    public RegisterRequest {
        if (phoneE164 != null) {
            phoneE164 = phoneE164.trim();
            if (phoneE164.isEmpty()) {
                phoneE164 = null;
            }
        }
    }

    @AssertTrue(message = "Si notificationPreference es SMS, phoneE164 es obligatorio (formato E.164, ej. +573001234567).")
    public boolean isSmsChannelValid() {
        if (notificationPreference == NotificationPreference.SMS) {
            if (phoneE164 == null || phoneE164.isBlank()) {
                return false;
            }
            return phoneE164.matches("^\\+[1-9]\\d{6,14}$");
        }
        return true;
    }
}

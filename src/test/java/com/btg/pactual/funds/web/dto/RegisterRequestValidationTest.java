package com.btg.pactual.funds.web.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.btg.pactual.funds.domain.NotificationPreference;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class RegisterRequestValidationTest {

    private final Validator validator;

    RegisterRequestValidationTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Test
    void emailOnlyChannel_okWithoutPhone() {
        RegisterRequest r = new RegisterRequest("a@b.com", "password12", NotificationPreference.EMAIL, null);
        assertThat(validator.validate(r)).isEmpty();
    }

    @Test
    void smsWithoutPhone_invalid() {
        RegisterRequest r = new RegisterRequest("a@b.com", "password12", NotificationPreference.SMS, null);
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(r);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getMessage().contains("SMS"));
    }

    @Test
    void smsWithoutPlus_invalid() {
        RegisterRequest r = new RegisterRequest("a@b.com", "password12", NotificationPreference.SMS, "573001234567");
        assertThat(validator.validate(r)).isNotEmpty();
    }

    @Test
    void smsE164_ok() {
        RegisterRequest r = new RegisterRequest("a@b.com", "password12", NotificationPreference.SMS, "+573001234567");
        assertThat(validator.validate(r)).isEmpty();
    }
}

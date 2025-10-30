package com.hms.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UniquePhoneValidator implements ConstraintValidator<UniquePhone, String> {
    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        // Only check for null or blank, uniqueness is handled in the service/controller
        return phone != null && !phone.isBlank();
    }
}

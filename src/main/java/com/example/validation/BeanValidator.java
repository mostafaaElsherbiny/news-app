package com.example.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;

public class BeanValidator {
    private static final Validator validator;

    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * Validate an object using Bean Validation annotations
     */
    public static <T> ValidationResult validate(T object) {
        ValidationResult result = new ValidationResult();

        if (object == null) {
            result.addError("Request body is required");
            return result;
        }

        Set<ConstraintViolation<T>> violations = validator.validate(object);

        for (ConstraintViolation<T> violation : violations) {
            result.addError(violation.getMessage());
        }

        return result;
    }
}

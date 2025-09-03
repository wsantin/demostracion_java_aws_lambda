package com.app.employee.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DocumentValidator.class)
@Documented
public @interface ValidDocument {
    String message() default "Invalid document number format";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
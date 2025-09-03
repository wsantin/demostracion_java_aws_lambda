package com.app.employee.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class DocumentValidator implements ConstraintValidator<ValidDocument, String> {
    
    private static final Pattern DNI_PATTERN = Pattern.compile("^[0-9]{8}$");
    private static final Pattern RUC_PATTERN = Pattern.compile("^[0-9]{11}$");
    private static final Pattern PASSPORT_PATTERN = Pattern.compile("^[A-Z0-9]{6,15}$");
    private static final Pattern FOREIGN_ID_PATTERN = Pattern.compile("^[A-Z0-9]{6,20}$");
    
    @Override
    public void initialize(ValidDocument constraintAnnotation) {
        // Initialization if needed
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        
        // Remove spaces and convert to uppercase
        String cleanValue = value.replaceAll("\\s", "").toUpperCase();
        
        // Validate based on patterns
        return DNI_PATTERN.matcher(cleanValue).matches() ||
               RUC_PATTERN.matcher(cleanValue).matches() ||
               PASSPORT_PATTERN.matcher(cleanValue).matches() ||
               FOREIGN_ID_PATTERN.matcher(cleanValue).matches();
    }
}
package com.app.employee.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.owasp.encoder.Encode;

import java.util.regex.Pattern;

public class XSSValidator implements ConstraintValidator<XSSValidation, String> {
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
        ".*(<script.*?>.*?</script>|<.*?javascript:.*?>|<.*?on\\w+\\s*=|<iframe.*?>|<object.*?>|<embed.*?>|<applet.*?>).*",
        Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        ".*\\b(exec|execute|select|insert|update|delete|drop|create|alter|union)\\b.*|.*(;|--|xp_|sp_).*|.*('\\s*OR\\s*|\"\\s*OR\\s*).*",
        Pattern.CASE_INSENSITIVE
    );
    
    @Override
    public void initialize(XSSValidation constraintAnnotation) {
        // Initialization if needed
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        
        // Check for XSS patterns
        if (XSS_PATTERN.matcher(value).matches()) {
            return false;
        }
        
        // Check for SQL injection patterns
        if (SQL_INJECTION_PATTERN.matcher(value).matches()) {
            return false;
        }
        
        // Encode and compare
        String encoded = Encode.forHtml(value);
        
        // If encoding changes the string significantly, it might contain malicious content
        // Allow some basic HTML entities
        String basicDecoded = encoded
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#x27;", "'")
            .replace("&#x2f;", "/");
        
        return basicDecoded.equals(value);
    }
}
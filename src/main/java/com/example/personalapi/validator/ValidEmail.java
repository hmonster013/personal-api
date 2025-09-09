package com.example.personalapi.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = EmailValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmail {

    String message() default "{email.format}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    boolean allowDisposable() default true;

    boolean checkDomain() default false;
}

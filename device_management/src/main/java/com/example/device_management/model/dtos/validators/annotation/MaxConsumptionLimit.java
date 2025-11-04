package com.example.device_management.model.dtos.validators.annotation;

import com.example.device_management.model.dtos.validators.MaxConsumptionValidator;
import jakarta.validation.Constraint;

import java.lang.annotation.*;

@Target({
        ElementType.FIELD,
        ElementType.METHOD,
        ElementType.PARAMETER,
        ElementType.ANNOTATION_TYPE,
        ElementType.TYPE_USE,
        ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = MaxConsumptionValidator.class)
public @interface MaxConsumptionLimit {
    double value() default 0.0d;

    String message() default "Maximum consumption must be at least be {value}";

    Class<?>[] groups() default {};

    Class<? extends jakarta.validation.Payload>[] payload() default {};
}

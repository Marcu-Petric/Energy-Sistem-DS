package com.example.device_management.model.dtos.validators;

import com.example.device_management.model.dtos.validators.annotation.MaxConsumptionLimit;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.annotation.*;


public class MaxConsumptionValidator implements ConstraintValidator<MaxConsumptionLimit, Double> {

    private double maxLimit;

    @Override
    public void initialize(MaxConsumptionLimit constraintAnnotation) {
        this.maxLimit = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value.compareTo(maxLimit) >= 0;
    }
}

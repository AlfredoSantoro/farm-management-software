package com.agricolacertini.application.model.api.ordini.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PesoOrQuantitaRequiredValidator.class)
@Documented
public @interface PesoOrQuantitaRequired {

    String message() default "Almeno uno tra peso e quantita deve essere valorizzato";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

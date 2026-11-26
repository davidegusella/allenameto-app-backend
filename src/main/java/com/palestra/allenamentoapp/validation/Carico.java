package com.palestra.allenamentoapp.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Kg di una serie: obbligatorio, non negativo, al massimo 2 decimali (come la colonna DECIMAL(8,2)). */
@NotNull
@DecimalMin("0.0")
@DecimalMax("999999.99")
@Digits(integer = 6, fraction = 2)
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Carico {
  String message() default "carico non valido";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}

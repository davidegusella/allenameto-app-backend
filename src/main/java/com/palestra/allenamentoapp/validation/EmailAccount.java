package com.palestra.allenamentoapp.validation;

import com.palestra.allenamentoapp.model.AppUser;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Email di un account: indirizzo valido di al massimo {@link AppUser#LUNGHEZZA_EMAIL} caratteri.
 * Una sola annotazione per registrazione, recupero e modifica dell'account.
 */
@NotBlank
@Email
@Size(max = AppUser.LUNGHEZZA_EMAIL)
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface EmailAccount {
  String message() default "indirizzo non valido";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}

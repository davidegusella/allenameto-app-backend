package com.palestra.allenamentoapp.validation;

import com.palestra.allenamentoapp.model.AppUser;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Password di un account, con le regole di {@link AppUser}.
 * Una sola annotazione per registrazione, recupero e modifica dell'account.
 */
@NotBlank
@Size(min = AppUser.PASSWORD_MIN, max = AppUser.PASSWORD_MAX)
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Password {
  String message() default AppUser.PASSWORD_REGOLA;

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}

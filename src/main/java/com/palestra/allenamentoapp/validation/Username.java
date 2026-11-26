package com.palestra.allenamentoapp.validation;

import com.palestra.allenamentoapp.model.AppUser;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Username pubblico: lettere, numeri, punto e trattino basso.
 * Una sola annotazione per registrazione, recupero e modifica dell'account.
 */
@NotBlank
@Pattern(regexp = "^[a-zA-Z0-9_.]{3," + AppUser.LUNGHEZZA_USERNAME + "}$")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {
  String message() default
      "da 3 a " + AppUser.LUNGHEZZA_USERNAME + " caratteri tra lettere, numeri, punto e trattino basso";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}

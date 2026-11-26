package com.palestra.allenamentoapp.validation;

import com.palestra.allenamentoapp.model.WorkoutPlan;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Nome di una scheda, di una giornata o di un esercizio. */
@NotBlank
@Size(max = WorkoutPlan.LUNGHEZZA_NOME)
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface NomeElemento {
  String message() default "nome non valido";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}

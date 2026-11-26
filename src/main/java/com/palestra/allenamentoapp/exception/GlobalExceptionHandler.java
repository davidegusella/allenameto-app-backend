package com.palestra.allenamentoapp.exception;

import com.palestra.allenamentoapp.dto.response.ErrorResponseDto;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Trasforma le eccezioni dei controller in risposte {@link ErrorResponseDto} con il codice HTTP adatto.
 * Gli errori imprevisti finiscono nel log; all'utente arriva solo un messaggio generico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorResponseDto> handleApi(ApiException ex) {
    return ResponseEntity.status(ex.getStatus()).body(ErrorResponseDto.di(ex.getStatus(), ex.getMessage()));
  }

  @ExceptionHandler(NoResourceFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorResponseDto handleNoResource(NoResourceFoundException ex) {
    return ErrorResponseDto.di(HttpStatus.NOT_FOUND, "Indirizzo non trovato.");
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
  public ErrorResponseDto handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
    return ErrorResponseDto.di(HttpStatus.METHOD_NOT_ALLOWED, "Operazione non consentita su questo indirizzo.");
  }

  /** Riporta il primo campo non valido, per esempio "name: must not be blank" */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorResponseDto handleValidation(MethodArgumentNotValidException ex) {
    String message = "Dati non validi";
    List<FieldError> errori = ex.getBindingResult().getFieldErrors();
    if (!errori.isEmpty()) {
      FieldError primo = errori.get(0);
      message = primo.getField() + ": " + primo.getDefaultMessage();
    }
    return new ErrorResponseDto("VALIDATION_ERROR", message);
  }

  /** JSON malformato, valori enum sconosciuti o id non numerici */
  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorResponseDto handleUnreadable(Exception ex) {
    return ErrorResponseDto.di(HttpStatus.BAD_REQUEST, "Formato della richiesta non valido.");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorResponseDto handleDatabaseConflict(DataIntegrityViolationException ex) {
    return ErrorResponseDto.di(HttpStatus.CONFLICT, "Operazione in conflitto. Aggiorna i dati e riprova.");
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ErrorResponseDto handleGeneric(Exception ex) {
    log.error("Errore applicativo", ex);
    return ErrorResponseDto.di(
        HttpStatus.INTERNAL_SERVER_ERROR, "Salvataggio non confermato. Riprova o controlla il server.");
  }
}

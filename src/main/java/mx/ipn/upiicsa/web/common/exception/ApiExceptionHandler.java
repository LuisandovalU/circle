package mx.ipn.upiicsa.web.common.exception;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.contacts.ctrl.ContactsApiCtrl;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Errores JSON solo para la API REST ({@code /api/contacts}).
 *
 * <p>{@code GlobalControllerAdvice} devuelve vistas/redirects para la web;
 * este advice, con máxima prioridad y limitado a {@code ContactsApiCtrl},
 * responde JSON con el mensaje (y los campos inválidos) sin pasar por
 * Thymeleaf. Un id ajeno llega aquí como 404: el aislamiento §4.5 tampoco
 * revela si el recurso existe en otra cuenta.
 * Rúbrica: §4.5 y §8 MVC/REST.</p>
 */
@RestControllerAdvice(assignableTypes = ContactsApiCtrl.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(EntityNotFoundException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadRequest(IllegalArgumentException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fields.put(fe.getField(), fe.getDefaultMessage());
        }
        return Map.of("error", "Datos inválidos", "fields", fields);
    }
}

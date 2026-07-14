package org.abnamro.recipemanagementservice.expection;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecipeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRecipeNotFoundException(RecipeNotFoundException recipeNotFoundException) {
        return build(HttpStatus.NOT_FOUND, List.of(recipeNotFoundException.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException methodArgumentNotValidException) {
        List<String> methodArgsErrorMessages = methodArgumentNotValidException.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.toList());
        return build(HttpStatus.BAD_REQUEST, methodArgsErrorMessages);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception exception) {
        log.error("Unexpected exception", exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, List.of("Internal server error"));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus httpStatus, List<String> messages) {
        ErrorResponse body = new ErrorResponse(httpStatus.value(), messages);
        return ResponseEntity.status(httpStatus).body(body);
    }
}

package ru.itq.docs.backend.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class ControllerAdvice {
    // ошибки валидации @Valid
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse methodArgumentNotValidException(MethodArgumentNotValidException exception) {
        String message = exception.getFieldErrors().stream()
                .map(fieldError -> "Поле " + fieldError.getField() + " " + fieldError.getDefaultMessage() + ". ")
                .reduce(" ", String::concat);
        message = message.strip();
        log.warn("Invalid request, validation error: {}", message);
        return new ErrorResponse(400, message);
    }

    // ошибки валидации @Validation
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ErrorResponse handleConstraintViolationException(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String fieldName = path.substring(path.lastIndexOf(".") + 1);
                    return  fieldName +  " " + violation.getMessage() + ". ";
                })
                .reduce("", String::concat);
        message = message.strip();
        log.warn("Invalid request, validation error: {}", message);
        return new ErrorResponse(400, message);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ErrorResponse missingRequestHeaderException(MissingRequestHeaderException exception) {
        String message = exception.getLocalizedMessage();
        log.warn("Invalid request, missing request header: {}", message);
        return new ErrorResponse(400, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse methodArgumentTypeMismatchException(MethodArgumentTypeMismatchException exception) {
        log.warn("Invalid request, invalid request param: {}", exception.getName());
        return new ErrorResponse(400, "Некорректное значение параметра " + exception.getName());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler
    public ErrorResponse notFoundException(ItemNotFoundException exception) {
        log.warn("Invalid request, item not found: {}", exception.getMessage());
        return new ErrorResponse(404, exception.getMessage());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ErrorResponse dataIntegrityViolationException(DataIntegrityViolationException exception) {
        String usermessage = "Нарушение уникальности или целостности данных";
        if (exception.getMessage().contains("documents_number_key")) {
            usermessage = "Документ с указанным номером уже существует";
        }
        log.error("Invalid request, data integrity violation", exception);
        return new ErrorResponse(409, usermessage);
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler
    public ErrorResponse error(Exception e) {
        log.error("Error", e);
        return new ErrorResponse(500, "Ошибка сервера");
    }
}

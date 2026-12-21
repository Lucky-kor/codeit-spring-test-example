package com.codeit.codeitspringtestexample.advice;

import com.codeit.codeitspringtestexample.exception.BusinessLogicException;
import com.codeit.codeitspringtestexample.response.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionAdvice {

    // BindingResult 처리
    @ExceptionHandler
    public ResponseEntity handleMethodBindingResultHandler(MethodArgumentNotValidException e) {
        ErrorResponse errorResponse = ErrorResponse.of(e.getBindingResult());
        return ResponseEntity.badRequest().body(errorResponse);
    }

    // ConstraintViolation 처리
    @ExceptionHandler
    public ResponseEntity handleConstraintViolationExceptionHandler(ConstraintViolationException e) {
        ErrorResponse errorResponse = ErrorResponse.of(e.getConstraintViolations());
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler
    public ResponseEntity handleBusinessLogicExceptionHandler(BusinessLogicException be) {
        // 저 예외 객체로 응답(ErrorResponse)를 만들어야 합니다.
        ErrorResponse errorResponse = ErrorResponse.of(be.getExceptionCode());

        return new ResponseEntity<>(errorResponse,
                HttpStatus.valueOf(errorResponse.getStatus()));
    }
}

package com.codeit.codeitspringtestexample.advice;

import com.codeit.codeitspringtestexample.exception.BusinessLogicException;
import com.codeit.codeitspringtestexample.exception.ExceptionCode;
import com.codeit.codeitspringtestexample.response.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 컨트롤러에서 처리하지 않은 예외를 공통 JSON 응답으로 변환합니다.
 * 이 프로젝트의 MVC 슬라이스 테스트에서도 Spring이 이 클래스를 찾아 등록합니다.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionAdvice {

    /**
     * 요청 본문의 DTO가 검증을 통과하지 못한 경우입니다.
     *
     * @param e 잘못된 필드와 이유를 담은 예외
     * @return 필드별 오류를 담은 400 응답
     */
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleMethodBindingResultHandler(MethodArgumentNotValidException e) {
        // 입력값은 기록하지 않고 오류 개수만 출력합니다.
        log.debug("요청 본문 검증 실패, fieldErrors={}", e.getBindingResult().getFieldErrorCount());
        return ResponseEntity.badRequest().body(ErrorResponse.of(e.getBindingResult()));
    }

    /**
     * 클래스에 {@code @Validated}를 붙인 컨트롤러의 메서드 인자가 제약을 위반한 경우입니다.
     *
     * @param e 조건을 위반한 인자들의 정보
     * @return 인자별 오류를 담은 400 응답
     */
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleConstraintViolationExceptionHandler(ConstraintViolationException e) {
        // DTO의 필드 오류와 메서드 인자의 제약 위반은 서로 다른 목록에 담습니다.
        return ResponseEntity.badRequest().body(ErrorResponse.of(e.getConstraintViolations()));
    }

    /**
     * 서비스가 지정한 예외 종류에 맞춰 응답 상태와 본문을 함께 결정합니다.
     *
     * @param e 회원 미존재 또는 중복 예외
     * @return 해당 규칙에 맞는 404 또는 409 응답
     */
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleBusinessLogicExceptionHandler(BusinessLogicException e) {
        ExceptionCode code = e.getExceptionCode();
        // 수업에서는 WARN을 관찰하기 위해 예외 코드와 HTTP 상태를 한 번만 남깁니다.
        log.warn("회원 요청 거절, code={}, status={}", code.getCode(), code.getStatus());
        return ResponseEntity.status(code.getStatus()).body(ErrorResponse.of(code));
    }
}

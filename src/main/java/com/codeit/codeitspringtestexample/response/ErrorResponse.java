package com.codeit.codeitspringtestexample.response;

import com.codeit.codeitspringtestexample.exception.ExceptionCode;
import jakarta.validation.ConstraintViolation;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Set;

/**
 * 클라이언트가 읽는 오류 응답입니다. 상태와 메시지는 공통이고, 검증 오류일 때만
 * 요청 본문이나 메서드 인자 중 해당하는 쪽의 목록을 채웁니다.
 */
@Getter
public class ErrorResponse {
    /** 실제 HTTP 상태와 함께 확인할 숫자입니다. */
    private final int status;
    /** 어떤 오류인지 설명하는 문자열입니다. */
    private final String message;
    /** 요청 본문의 필드 오류입니다. 예를 들어 이메일 형식이 잘못된 경우입니다. */
    private List<FieldError> fieldErrors;
    /** 경로 변수 등 메서드 인자에 지정한 제약을 위반한 목록입니다. */
    private List<ConstraintViolationError> violationErrors;

    /**
     * 모든 응답의 공통 정보를 먼저 채웁니다.
     *
     * @param status HTTP 상태 번호
     * @param message 응답 메시지
     */
    private ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }

    /**
     * 요청 본문에서 유효성 검사를 통과하지 못한 필드를 모읍니다.
     *
     * @param bindingResult Spring MVC가 수집한 검증 결과
     * @return fieldErrors가 있는 400 응답 본문
     */
    public static ErrorResponse of(BindingResult bindingResult) {
        // HTTP 상태와 JSON의 status가 모두 400이어야 합니다.
        ErrorResponse response = of(HttpStatus.BAD_REQUEST);
        response.fieldErrors = FieldError.of(bindingResult);
        return response;
    }

    /**
     * 메서드 인자에 선언한 제약의 위반 내용을 모읍니다.
     *
     * @param violations 검증이 실패한 경로와 원인
     * @return violationErrors가 있는 400 응답 본문
     */
    public static ErrorResponse of(Set<ConstraintViolation<?>> violations) {
        ErrorResponse response = of(HttpStatus.BAD_REQUEST);
        response.violationErrors = ConstraintViolationError.of(violations);
        return response;
    }

    /**
     * 회원 서비스에서 선택한 예외 코드의 상태와 메시지를 사용합니다.
     *
     * @param exceptionCode 비즈니스 예외의 종류
     * @return 회원 관련 오류 응답 본문
     */
    public static ErrorResponse of(ExceptionCode exceptionCode) {
        return new ErrorResponse(exceptionCode.getStatus(), exceptionCode.getMessage());
    }

    /**
     * HTTP 표준 설명을 기본 메시지로 사용합니다.
     *
     * @param httpStatus 응답 상태
     * @return 상태와 기본 메시지가 있는 본문
     */
    public static ErrorResponse of(HttpStatus httpStatus) {
        return of(httpStatus, httpStatus.getReasonPhrase());
    }

    /**
     * 응답 상태에 직접 정한 메시지를 붙입니다.
     *
     * @param httpStatus 응답 상태
     * @param message 클라이언트에게 전달할 설명
     * @return 상태와 직접 지정한 메시지가 있는 본문
     */
    public static ErrorResponse of(HttpStatus httpStatus, String message) {
        return new ErrorResponse(httpStatus.value(), message);
    }

    /** DTO 검증에서 실패한 필드 한 개입니다. JSON에서는 fieldErrors 배열의 한 항목입니다. */
    @Getter
    public static class FieldError {
        /** DTO에서 조건을 어긴 필드 이름입니다. */
        private final String field;
        /** 검증을 통과하지 못한 입력값입니다. */
        private final Object rejectedValue;
        /** 검증 애노테이션이 제공한 안내 문구입니다. */
        private final String reason;

        /**
         * 필드 하나의 실패 정보를 담습니다.
         *
         * @param field 필드 이름
         * @param rejectedValue 거절된 값
         * @param reason 거절 사유
         */
        private FieldError(String field, Object rejectedValue, String reason) {
            this.field = field;
            this.rejectedValue = rejectedValue;
            this.reason = reason;
        }

        /**
         * Spring에서 전달한 각 오류를 API에서 보여 줄 형태로 바꿉니다.
         *
         * @param bindingResult DTO 검증 결과
         * @return 응답에 담을 필드 오류 목록
         */
        public static List<FieldError> of(BindingResult bindingResult) {
            // 여러 필드가 한꺼번에 실패할 수 있으므로 목록으로 돌려줍니다.
            return bindingResult.getFieldErrors().stream()
                    .map(error -> new FieldError(
                            error.getField(),
                            error.getRejectedValue() == null ? "" : error.getRejectedValue().toString(),
                            error.getDefaultMessage()))
                    .toList();
        }
    }

    /** 경로 변수 등 메서드 인자의 제약 위반 한 건입니다. */
    @Getter
    public static class ConstraintViolationError {
        /** 메서드와 인자를 찾을 수 있는 경로입니다. */
        private final String propertyPath;
        /** 제약을 만족하지 못한 값입니다. */
        private final Object rejectedValue;
        /** 제약을 어긴 이유입니다. */
        private final String reason;

        /**
         * 메서드 인자 하나의 실패 정보를 담습니다.
         *
         * @param propertyPath 오류 위치
         * @param rejectedValue 제약을 위반한 값
         * @param reason 검증 메시지
         */
        private ConstraintViolationError(String propertyPath, Object rejectedValue, String reason) {
            this.propertyPath = propertyPath;
            this.rejectedValue = rejectedValue;
            this.reason = reason;
        }

        /**
         * 각 위반에서 인자 경로와 값, 설명을 추출합니다.
         *
         * @param violations 인자 검증 결과
         * @return 응답에 담을 제약 위반 목록
         */
        public static List<ConstraintViolationError> of(Set<ConstraintViolation<?>> violations) {
            // 값이 null인 경우에도 오류 응답을 만드는 도중 예외가 발생하지 않게 합니다.
            return violations.stream()
                    .map(error -> new ConstraintViolationError(
                            error.getPropertyPath().toString(),
                            error.getInvalidValue() == null ? "" : error.getInvalidValue().toString(),
                            error.getMessage()))
                    .toList();
        }
    }
}

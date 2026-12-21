package com.codeit.codeitspringtestexample.exception;

import lombok.Getter;

/**
 * 회원 서비스에서 발생한 업무 규칙 위반을 예외 처리기로 전달합니다.
 * 서비스는 어떤 문제가 생겼는지 정하고, 전역 예외 처리기가 HTTP 응답을 만듭니다.
 */
@Getter
public class BusinessLogicException extends RuntimeException {

    /** HTTP 상태와 메시지, 로그용 식별자를 담은 예외 종류입니다. */
    private final ExceptionCode exceptionCode;

    /**
     * 예외 메시지와 코드가 같은 규칙을 가리키도록 한 곳에서 가져옵니다.
     *
     * @param exceptionCode 회원을 찾지 못했거나 중복이 발생한 이유
     */
    public BusinessLogicException(ExceptionCode exceptionCode) {
        // getMessage()로도 같은 설명을 읽을 수 있습니다.
        super(exceptionCode.getMessage());
        this.exceptionCode = exceptionCode;
    }
}

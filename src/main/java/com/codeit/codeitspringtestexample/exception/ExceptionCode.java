package com.codeit.codeitspringtestexample.exception;

import lombok.Getter;

/** 회원 예외 한 종류에 HTTP 상태, 응답 메시지, 로그 검색용 코드를 연결합니다. */
@Getter
public enum ExceptionCode {
    /** 조회, 수정, 삭제할 ID가 저장소에 없을 때 사용합니다. */
    MEMBER_NOT_FOUND(404, "Member Not Found", "ME-001"),

    /** 이메일과 전화번호 중복은 같은 응답을 사용합니다. */
    MEMBER_EXISTS(409, "Member Already Exists", "ME-002");

    /** 응답에 사용할 HTTP 상태 번호입니다. */
    private final int status;
    /** 응답 본문에서 클라이언트가 읽을 설명입니다. */
    private final String message;
    /** 응답 메시지가 바뀌어도 로그에서 찾기 위한 고유 식별자입니다. */
    private final String code;

    /**
     * 위 상수 하나에 필요한 정보를 함께 지정합니다.
     *
     * @param status HTTP 상태 번호
     * @param message 오류 설명
     * @param code 로그 식별자
     */
    ExceptionCode(int status, String message, String code) {
        this.status = status;
        this.message = message;
        this.code = code;
    }
}

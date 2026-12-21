package com.codeit.codeitspringtestexample.tdd;

import java.util.regex.Pattern;

/**
 * TDD 실습에서 테스트를 하나씩 추가하며 완성한 비밀번호 검사기입니다.
 * 수업에서 정한 길이와 문자 조합을 검사하며 비밀번호를 저장하거나 출력하지 않습니다.
 */
public class PasswordValidator {

    /**
     * 앞의 네 조건은 필요한 문자가 하나 이상 있는지 각각 확인합니다.
     * 마지막 조건은 허용 문자 이외의 입력을 막고 전체 길이를 제한합니다.
     */
    private static final String PASSWORD_PATTERN =
            "(?=.*[a-z])"              // 영문 소문자
            + "(?=.*[A-Z])"            // 영문 대문자
            + "(?=.*[0-9])"            // 숫자
            + "(?=.*[~!@])"            // 물결표, 느낌표, 골뱅이 중 하나 이상
            + "[a-zA-Z0-9~!@]{8,20}";  // 위 문자들로만 구성한 8~20자

    /**
     * 모든 조건을 만족하면 예외 없이 끝납니다.
     *
     * @param password 검사할 비밀번호
     * @throws IllegalArgumentException 입력이 null이거나 규칙을 하나라도 어긴 경우
     */
    public void validate(String password) {
        // null이면 왼쪽 조건이 참이므로 오른쪽의 정규식 검사는 건너뜁니다.
        if (password == null || !Pattern.matches(PASSWORD_PATTERN, password)) {
            throw new IllegalArgumentException("Invalid password");
        }
    }
}

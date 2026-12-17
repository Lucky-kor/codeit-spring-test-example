package com.codeit.codeitspringtestexample.junit.basic.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 이름 검증과 예외 검증에 사용하는 사람입니다. Lombok이 생성자와 조회 메서드를 만듭니다. */
@Getter
@AllArgsConstructor
public class Person {
    /** 생성자의 첫 번째 인자로 받는 이름입니다. */
    private String firstName;

    /** 생성자의 두 번째 인자로 받는 성입니다. */
    private String lastName;

    /**
     * 이름과 성 사이에 공백을 한 칸 넣습니다.
     *
     * @return 이름이 Lucky이고 성이 Kim이면 {@code "Lucky Kim"}
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * 지원하지 않는 기능을 호출했을 때의 동작을 연습합니다.
     *
     * @throws UnsupportedOperationException 나이 조회는 아직 지원하지 않아 항상 발생합니다.
     */
    public void getAge() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

package com.codeit.codeitspringtestexample.junit.basic;

import com.codeit.codeitspringtestexample.junit.basic.entity.Person;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 검증하려는 내용에 따라 JUnit의 단언 메서드를 골라 봅니다.
 * 여기서는 메서드의 출처를 볼 수 있도록 {@code Assertions}를 함께 적었습니다.
 */
public class BasicAssertionsExample {

    /** 값이 정확히 얼마인지 알고 있다면 실패할 때 두 값을 보여 주는 assertEquals가 편리합니다. */
    @Test
    @DisplayName("3과 5의 합은 8이다")
    void basicAssertions() {
        // given
        Calculator calculator = new Calculator();

        // when
        int result = calculator.sum(3, 5);

        // then - 기대값과 실제값이 같아야 통과합니다.
        Assertions.assertEquals(8, result);
    }

    /** 결과가 특정 조건을 만족하는지 확인할 때는 assertTrue를 사용합니다. */
    @Test
    @DisplayName("두 음수 -3과 -5를 더한 결과는 음수다")
    void sumIsNegative() {
        // given
        Calculator calculator = new Calculator();

        // when
        int result = calculator.sum(-3, -5);

        // then - 비교식의 결과가 true인지 검사합니다.
        Assertions.assertTrue(result < 0);
    }

    /** 한 사람의 이름과 관련된 세 가지 검증을 묶어 실패한 항목을 한 번에 확인합니다. */
    @Test
    @DisplayName("이름과 성이 저장되고 전체 이름에는 공백이 한 칸 들어간다")
    void person_create_test() {
        // given - 생성자의 첫 번째 인자가 이름, 두 번째 인자가 성입니다.
        String firstName = "Lucky";
        String lastName = "Kim";

        // when
        Person person = new Person(firstName, lastName);

        // then - 각 () -> 뒤의 검증은 앞선 검증이 실패해도 실행됩니다.
        Assertions.assertAll(
                () -> Assertions.assertEquals(firstName, person.getFirstName()),
                () -> Assertions.assertEquals(lastName, person.getLastName()),
                () -> Assertions.assertEquals("Lucky Kim", person.getFullName())
        );
    }

    /** 아직 지원하지 않는 기능이 약속한 예외를 던지는지 확인합니다. */
    @Test
    @DisplayName("나이를 조회하면 UnsupportedOperationException이 발생한다")
    void person_getAge_exception_test() {
        // given
        Person person = new Person("Lucky", "Kim");

        // when + then - JUnit이 직접 호출할 수 있도록 실행할 코드를 전달합니다.
        // getAge()를 이 줄보다 먼저 호출하면 예외가 검증 밖으로 빠져나갑니다.
        Assertions.assertThrows(UnsupportedOperationException.class, () -> person.getAge());
    }
}

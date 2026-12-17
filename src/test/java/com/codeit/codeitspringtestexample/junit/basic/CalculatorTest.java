package com.codeit.codeitspringtestexample.junit.basic;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 계산기의 동작을 한 가지씩 확인하는 단위 테스트입니다.
 * 각 메서드의 {@code @DisplayName}을 읽고 입력과 예상 결과를 먼저 떠올려 보세요.
 */
public class CalculatorTest {

    /** 클래스 전체를 실행해도 첫 테스트 전에 한 번만 출력합니다. */
    @BeforeAll
    static void setUp() {
        System.out.println("계산기 테스트 시작");
    }

    /** 모든 테스트가 끝난 뒤 한 번만 출력합니다. */
    @AfterAll
    static void tearDown() {
        System.out.println("계산기 테스트 종료");
    }

    /** 기대값을 미리 정해 두면 계산기가 실수로 뺄셈을 할 때 오류를 발견할 수 있습니다. */
    @Test
    @DisplayName("2와 3을 더하면 5가 된다")
    void additionTest() {
        // given - 계산기와 입력값을 준비합니다.
        Calculator calculator = new Calculator();
        int num1 = 2;
        int num2 = 3;

        // when - 검증하려는 메서드를 호출하고 반환값을 저장합니다.
        int actual = calculator.sum(num1, num2);

        // then - 첫 번째 자리에 기대값, 두 번째 자리에 실제값을 넣습니다.
        assertEquals(5, actual);
    }

    /** 0을 더했을 때 원래 수가 그대로인지 확인합니다. */
    @Test
    @DisplayName("7에 0을 더하면 7이 유지된다")
    void addZero() {
        // given
        Calculator calculator = new Calculator();

        // when
        int actual = calculator.sum(7, 0);

        // then
        assertEquals(7, actual);
    }

    /** 서로 다른 숫자를 사용하면 두 인자의 순서를 뒤집은 실수도 드러납니다. */
    @Test
    @DisplayName("2에서 5를 빼면 -3이 된다")
    void subtractionTest() {
        // given
        Calculator calculator = new Calculator();

        // when
        int actual = calculator.subtract(2, 5);

        // then
        assertEquals(-3, actual);
    }
}

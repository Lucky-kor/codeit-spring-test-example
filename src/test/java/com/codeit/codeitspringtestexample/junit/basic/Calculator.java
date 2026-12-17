package com.codeit.codeitspringtestexample.junit.basic;

/** 두 정수의 연산을 연습하는 계산기입니다. 테스트에서 직접 만들어 사용합니다. */
public class Calculator {

    /**
     * 두 수를 더합니다.
     *
     * @param a 첫 번째 정수
     * @param b 두 번째 정수
     * @return 두 정수의 합
     */
    public int sum(int a, int b) {
        return a + b;
    }

    /**
     * 첫 번째 수에서 두 번째 수를 뺍니다.
     *
     * @param a 빼기 전의 수
     * @param b 뺄 수
     * @return 두 수의 차이. 두 번째 수가 더 크면 음수가 됩니다.
     */
    public int subtract(int a, int b) {
        return a - b;
    }
}

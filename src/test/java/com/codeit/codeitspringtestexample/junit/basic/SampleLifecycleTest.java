package com.codeit.codeitspringtestexample.junit.basic;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * 두 테스트가 테스트 객체 하나를 함께 쓰는 모습을 관찰합니다.
 * 클래스 전체를 실행한 뒤 아래 설정을 PER_METHOD로 바꾸어 출력값을 비교해 보세요.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SampleLifecycleTest {

    /** 객체를 새로 만들 때마다 0으로 초기화되는 필드입니다. */
    private int counter = 0;

    /** 현재 객체의 값을 한 번 올립니다. 메서드 이름의 숫자는 실행 순서를 보장하지 않습니다. */
    @Test
    void test1() {
        // 두 메서드 중 어느 쪽이 먼저 실행되든 첫 출력은 1입니다.
        counter++;
        System.out.println("test1 실행 후 counter value = " + counter);
    }

    /** 다른 메서드와 같은 필드를 사용합니다. 이 메서드만 실행하면 1이 출력됩니다. */
    @Test
    void test2() {
        // 같은 객체에서 이미 한 번 증가했다면 이번에는 2가 됩니다.
        counter++;
        System.out.println("test2 실행 후 counter value = " + counter);
    }
}

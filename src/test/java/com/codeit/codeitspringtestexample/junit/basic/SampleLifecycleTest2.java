package com.codeit.codeitspringtestexample.junit.basic;

import org.junit.jupiter.api.*;

/**
 * 테스트 세 개를 실행하면서 준비와 정리가 몇 번 호출되는지 관찰합니다.
 * 기본 설정에서는 테스트마다 새 객체가 생기므로 전체에 한 번 실행하는 메서드에 static을 붙입니다.
 */
public class SampleLifecycleTest2 {
    /** 모든 테스트가 시작되기 전에 한 번 실행합니다. */
    @BeforeAll
    static void beforeAll() {
        System.out.println("===Before All====");
    }

    /** 각 테스트를 시작할 때마다 필요한 준비를 하는 자리입니다. */
    @BeforeEach
    void beforeEach() {
        // 테스트가 세 개이므로 클래스 전체 실행 시 이 줄도 세 번 출력됩니다.
        System.out.println("===Before Each====");
    }

    /** 각 테스트가 끝날 때마다 사용한 데이터를 정리하는 자리입니다. */
    @AfterEach
    void afterEach() {
        System.out.println("===After Each====");
    }

    /** 마지막 테스트의 정리까지 끝나면 한 번 실행합니다. */
    @AfterAll
    static void afterAll() {
        System.out.println("===After All====");
    }

    /** 이 출력 바로 앞에 Before Each가 있는지 찾아보세요. */
    @Test
    void test1() {
        System.out.println("===test1====");
    }

    /** 이 메서드만 실행해도 전후 준비와 정리가 실행되는지 확인해 보세요. */
    @Test
    void test2() {
        System.out.println("===test2====");
    }

    /** 이 출력 바로 뒤에 After Each가 있는지 찾아보세요. */
    @Test
    void test3() {
        System.out.println("===test3====");
    }
}

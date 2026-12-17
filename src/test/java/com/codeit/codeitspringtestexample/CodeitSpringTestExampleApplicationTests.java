package com.codeit.codeitspringtestexample;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Spring이 설정과 객체를 준비하는 공간을 애플리케이션 컨텍스트라고 합니다.
 * 이 클래스는 컨텍스트가 정상적으로 만들어지는지 확인하고, 출력으로 실행 순서를 보여 줍니다.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CodeitSpringTestExampleApplicationTests {

    /** 컨텍스트를 준비하다가 문제가 생기면 메서드 본문을 실행하기 전에 테스트가 실패합니다. */
    @Test
    @Order(1)
    @DisplayName("컨텍스트가 올바르게 모두 로딩되어야 합니다.")
    void contextLoads() {
        // 이 출력은 실행 위치를 보여 줍니다. 출력 문자열 자체를 검증하지는 않습니다.
        System.out.println("contextLoads called");
    }

    /** 코드에는 test2보다 위에 있지만 순서 번호가 더 크므로 나중에 실행됩니다. */
    @Test
    @Order(3)
    @DisplayName("순서 관찰 • test 실행")
    void test() {
        System.out.println("test called");
    }

    /** 두 번째 출력입니다. 바로 위 메서드의 순서 번호와 비교해 보세요. */
    @Test
    @Order(2)
    @DisplayName("순서 관찰 • test2 실행")
    void test2() {
        System.out.println("test2 called");
    }

    /** 마지막 출력입니다. 다른 테스트의 결과를 사용할 필요는 없습니다. */
    @Test
    @Order(4)
    @DisplayName("순서 관찰 • test3 실행")
    void test3() {
        System.out.println("test3 called");
    }

}

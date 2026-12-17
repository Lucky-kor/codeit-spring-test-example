package com.codeit.codeitspringtestexample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Spring Boot가 애플리케이션 설정을 찾는 출발점입니다. 컨텍스트 테스트도 이 설정을 사용합니다. */
@SpringBootApplication
public class CodeitSpringTestExampleApplication {

    /**
     * 애플리케이션을 시작합니다. JUnit 테스트는 IDE나 Gradle에서 따로 실행할 수 있습니다.
     *
     * @param args 실행할 때 전달한 명령행 인자
     */
    public static void main(String[] args) {
        // 이 클래스의 설정을 바탕으로 Spring이 관리할 객체들을 준비합니다.
        SpringApplication.run(CodeitSpringTestExampleApplication.class, args);
    }

}

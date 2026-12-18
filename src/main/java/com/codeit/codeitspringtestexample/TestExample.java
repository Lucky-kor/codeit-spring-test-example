package com.codeit.codeitspringtestexample;

import com.codeit.codeitspringtestexample.member.entity.Member;

import java.util.UUID;

/**
 * 수업에서 비교한 두 가지 회원 객체 생성 방법입니다.
 * 두 메서드 모두 자바 객체만 생성하며 DB에 저장하지 않습니다.
 */
public class TestExample {

    /**
     * 생성자를 사용할 때는 ID, 이름, 이메일, 전화번호 순서에 맞춰 인자를 넘깁니다.
     *
     * @return 서비스 단위 테스트에서 이미 가입한 회원으로 쓸 수 있는 예시
     */
    public static Member existingMember() {
        // 실제 저장소를 쓰지 않는 상황에서 이미 발급된 ID를 가정합니다.
        return new Member(UUID.randomUUID(), "김러키", "lucky@cat.cat", "010-1234-4321");
    }

    /**
     * 빌더를 사용할 때는 각 값이 어떤 필드에 들어가는지 이름으로 읽을 수 있습니다.
     *
     * @return 저장 전이라 ID가 비어 있는 신규 회원
     */
    public static Member newMember() {
        // ID는 저장할 때 JPA가 채워 줍니다.
        return Member.builder()
                .name("김라떼")
                .email("cat@cat.cat")
                .phone("010-1111-1111")
                .build();
    }
}

package com.codeit.codeitspringtestexample.member;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spring이 연결한 서비스와 저장소가 H2에서 함께 동작하는지 확인합니다.
 * 테스트에 트랜잭션을 걸지 않아 서비스가 정상적으로 돌아오면 커밋된 데이터를 조회할 수 있습니다.
 */
@SpringBootTest
public class MemberIntegrationTest {

    /** 실제 가입 규칙과 트랜잭션이 적용되는 서비스입니다. */
    @Autowired
    private MemberService memberService;

    /** 서비스 호출이 끝난 다음 DB에 남은 결과를 확인할 저장소입니다. */
    @Autowired
    private MemberRepository memberRepository;

    /** 다른 회원에게 영향을 주지 않도록 이 테스트에서 생성한 회원 ID만 기억합니다. */
    private UUID savedId;

    /** 테스트 트랜잭션에 의한 자동 롤백이 없으므로 검증이 실패하더라도 정리합니다. */
    @AfterEach
    void removeCreatedMember() {
        if (savedId != null) {
            memberRepository.deleteById(savedId);
        }
    }

    /** 저장 전에는 없었던 ID를 사용해 가입한 회원을 다시 읽습니다. */
    @Test
    @DisplayName("회원 가입이 커밋되면 저장소에서 발급된 ID로 회원을 찾을 수 있다")
    void member_create_and_find_member_by_id() {
        // given - ID는 JPA가 발급합니다. 직접 UUID를 넣으면 신규 회원으로 판단하지 않을 수 있습니다.
        Member member = Member.builder()
                .name("김러키")
                .email("lucky@cat.cat")
                .phone("010-1234-1234")
                .build();

        // when - 서비스 호출이 끝나면 이 서비스가 시작한 트랜잭션도 끝납니다.
        Member saved = memberService.createMember(member);
        savedId = saved.getId();

        // then - 응답 객체만 믿지 않고 새 조회 결과를 처음 요청한 값과 비교합니다.
        assertNotNull(savedId);
        Member found = memberRepository.findById(savedId).orElseThrow();
        assertEquals(savedId, found.getId());
        assertEquals("김러키", found.getName());
        assertEquals("lucky@cat.cat", found.getEmail());
        assertEquals("010-1234-1234", found.getPhone());
    }
}

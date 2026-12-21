package com.codeit.codeitspringtestexample.member;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class MemberIntegrationTest {
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("주문 생성 후, 조회를 할 수 있다")
    void member_create_and_find_member_by_id() {
        // given(생성)
        Member member = Member.builder()
                .name("김러키")
                .email("lucky@cat.cat")
                .phone("010-1234-1234")
                .build();
        // when
        Member savedMember = memberService.createMember(member);
        Member findMember = memberRepository.findById(savedMember.getId())
                .orElse(null);
        // then
        assertEquals(savedMember.getName(), findMember.getName());
        assertEquals(savedMember.getEmail(), findMember.getEmail());
        assertEquals(savedMember.getPhone(), findMember.getPhone());
    }
}

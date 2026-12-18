package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {
    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("회원 가입 성공 테스트")
    void createMemberTest() {
        // given
        // 요청 파라미터의 Member 객체 생성
        Member member = new Member(
                UUID.randomUUID(),
                "김러키",
                "lucky@cat.cat",
                "010-0000-0000"
        );
//        doNothing().when(memberRepository).findByEmail(anyString());
//        doNothing().when(memberRepository).findByPhone(anyString());
        when(memberRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());
        when(memberRepository.findByPhone(anyString()))
                .thenReturn(Optional.empty());
        when(memberRepository.save(any(Member.class)))
                .thenReturn(member);
        // when
        Member savedMember = memberService.createMember(member);
        // then
        assertEquals(member.getEmail(), savedMember.getEmail());
        assertEquals(member.getPhone(), savedMember.getPhone());
        assertEquals(member.getName(), savedMember.getName());
    }

    @Test
    @DisplayName("중복되는 이메일을 사용하면 회원 가입이 실패합니다.")
    void createMember_Exists_Email() {
        // given
        Member member = new Member(
                UUID.randomUUID(),
                "김러키",
                "lucky@cat.cat",
                "010-0000-0000"
        );
        when(memberRepository.findByEmail(anyString()))
                .thenReturn(Optional.of(member));
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.createMember(member));
    }
}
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
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {
    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("회원 가입 성공 테스트")
    @Transactional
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
        verify(memberRepository, never())
                .findByPhone(anyString());
        verify(memberRepository, never())
                .save(any(Member.class));
    }

    @Test
    @DisplayName("중복되는 전화번호를 사용하면 회원 가입이 실패합니다.")
    void createMember_Exists_Phone() {
        // given
        Member member = new Member(
                UUID.randomUUID(),
                "김러키",
                "lucky@cat.cat",
                "010-0000-0000"
        );
        // 전화번호 검증의 경우, 이메일 검증에 성공한 이후에
        // 이메일 검증에 성공한다는것은 -> 중복되는 회원이 없어야 성공
        when(memberRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());
        // 전화번호 검증에서 실패해야 합니다.
        // 중복되는 회원이 있어야 실패합니다.(예외 발생)
        when(memberRepository.findByPhone(anyString()))
                .thenReturn(Optional.of(member));
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.createMember(member));
        verify(memberRepository, times(1))
                .findByPhone(anyString());
    }

//    @Test
//    @DisplayName("중복되는 전화번호를 사용하면 회원 가입이 실패합니다2")
//    void createMember_Exists_Phone_2() {
//        // given
//        Member member = new Member(
//                UUID.randomUUID(),
//                "김러키",
//                "lucky@cat.cat",
//                "010-0000-0000"
//        );
//        // 전화번호 검증의 경우, 이메일 검증에 성공한 이후에
//        // 이메일 검증에 성공한다는것은 -> 중복되는 회원이 없어야 성공
//        when(memberRepository.findByEmail(anyString()))
//                .thenReturn(Optional.of(member));
//        // 전화번호 검증에서 실패해야 합니다.
//        // 중복되는 회원이 있어야 실패합니다.(예외 발생)
//        // when, then
//        assertThrows(RuntimeException.class,
//                () -> memberService.createMember(member));
////        verify(memberRepository, times(1))
////                .findByPhone(anyString());
//    }

    // 회원 정보 수정에 대한 테스트케이스
    // 성공(요청한 데이터로 변경된 회원 정보를 반환하는가?)
    // 실패의 경우(2가지, 이메일, 전화번호 중복일 경우)
    @Test
    @DisplayName("회원 정보 수정 성공 테스트")
    void update_member_test() {
        // given
        // 요청 파라미터에 필요한 객체 생성
        Member member = Member.builder()
                .id(UUID.randomUUID())
                .name("김러키귀여웡")
                .phone("010-1234-5678")
                .build();
        // 실제 when으로 정의해야 하는 행동(메서드)는 총 4개입니다.
        when(memberRepository.findByEmail(any()))
                .thenReturn(Optional.empty());
        when(memberRepository.findByPhone(any()))
                .thenReturn(Optional.empty());
        // 다음으로 findById()
        when(memberRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(
                        Member.builder().build()
                ));
        when(memberRepository.save(any(Member.class)))
                .thenReturn(member);
        // when
        Member updatedMember = memberService.updateMember(member);
        // then
        assertEquals(member.getName(), updatedMember.getName());
        assertEquals(member.getPhone(), updatedMember.getPhone());
    }

    @Test
    @DisplayName("중복된 이메일로 업데이트가 불가능합니다.")
    void update_member_exists_email_test() {
        // given
        Member member = Member.builder().build();
        when(memberRepository.findByEmail(any()))
                .thenReturn(Optional.of(member));
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.updateMember(member));
        verify(memberRepository, times(1))
                .findByEmail(any());
    }

    @Test
    @DisplayName("중복된 전화번호로 업데이트가 불가능합니다.")
    void update_member_exists_phone_test() {
        // given
        Member member = Member.builder().build();
        when(memberRepository.findByEmail(any()))
                .thenReturn(Optional.empty());
        when(memberRepository.findByPhone(any()))
                .thenReturn(Optional.of(member));
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.updateMember(member));
    }

    @Test
    @DisplayName("없는 id로 회원 정보를 조회하면 예외가 발생합니다.")
    void find_member_exception_test() {
        // given
        when(memberRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.findMember(UUID.randomUUID()));
    }

    @Test
    @DisplayName("없는 id로 회원 삭제를 진행하면 예외가 발생합니다.")
    void delete_member_exception_test() {
        // given
        when(memberRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());
        // when, then
        assertThrows(RuntimeException.class,
                () -> memberService.deleteMember(UUID.randomUUID()));
    }
}
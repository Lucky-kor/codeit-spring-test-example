package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.exception.BusinessLogicException;
import com.codeit.codeitspringtestexample.exception.ExceptionCode;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 저장소의 응답을 미리 정하고 실제 회원 서비스의 판단을 확인하는 단위 테스트입니다.
 * MockitoExtension이 테스트마다 Mock을 준비합니다. Spring과 DB는 실행하지 않습니다.
 * 각 테스트에서 어느 줄까지 서비스가 진행될지 예측하고 verify와 비교해 보세요.
 */
@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    /** 실제 SQL을 실행하지 않고 테스트가 정한 결과를 반환하는 저장소입니다. */
    @Mock
    private MemberRepository memberRepository;

    /** 위 Mock을 생성자로 전달받아 실제 메서드를 실행할 테스트 대상입니다. */
    @InjectMocks
    private MemberService memberService;

    /** 신규 회원과 저장 후 ID를 받은 회원을 구분하면 서비스가 무엇을 반환했는지 알 수 있습니다. */
    @Test
    @DisplayName("이메일과 전화번호가 모두 중복되지 않으면 가입 후 발급된 ID를 받는다")
    void createMemberTest() {
        // given - 두 조회에서 빈 Optional은 같은 정보를 쓰는 회원이 없다는 뜻입니다.
        Member request = new Member(null, "김러키", "lucky@cat.cat", "010-0000-0000");
        Member saved = new Member(UUID.randomUUID(), "김러키", "lucky@cat.cat", "010-0000-0000");
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(memberRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(memberRepository.save(request)).thenReturn(saved);

        // when
        Member result = memberService.createMember(request);

        // then - 반환값과 저장 요청 횟수를 각각 확인합니다.
        assertEquals(saved.getId(), result.getId());
        assertEquals("lucky@cat.cat", result.getEmail());
        assertEquals("김러키", result.getName());
        assertEquals("010-0000-0000", result.getPhone());
        verify(memberRepository, times(1)).save(request);
    }

    /** 첫 검사에서 실패하면 전화번호 조회와 저장이 모두 생략됩니다. */
    @Test
    @DisplayName("가입 이메일이 중복되면 전화번호를 조회하거나 저장하지 않는다")
    void createMember_Exists_Email() {
        // given - 실행될 이메일 조회만 설정합니다.
        Member request = new Member(null, "김라떼", "lucky@cat.cat", "010-2222-2222");
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingMember()));

        // when - assertThrows는 발생한 예외를 돌려줍니다.
        BusinessLogicException error = assertThrows(BusinessLogicException.class,
                () -> memberService.createMember(request));

        // then - 이메일과 전화번호 중복은 같은 코드입니다. 다음 검사를 생략했는지도 확인합니다.
        assertEquals(ExceptionCode.MEMBER_EXISTS, error.getExceptionCode());
        verify(memberRepository, never()).findByPhone(any());
        verify(memberRepository, never()).save(any());
    }

    /** 두 번째 검사를 연습하려면 첫 번째 이메일 검사를 통과시켜야 합니다. */
    @Test
    @DisplayName("가입 전화번호가 중복되면 두 번째 검사에서 멈춘다")
    void createMember_Exists_Phone() {
        // given - 기존 회원과 전화번호만 같습니다.
        Member request = new Member(null, "김라떼", "latte@cat.cat", "010-0000-0000");
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(memberRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(existingMember()));

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class,
                () -> memberService.createMember(request));

        // then - 전화번호 검사까지 도달했지만 저장은 하지 않아야 합니다.
        assertEquals(ExceptionCode.MEMBER_EXISTS, error.getExceptionCode());
        verify(memberRepository).findByPhone(request.getPhone());
        verify(memberRepository, never()).save(any());
    }

    /** 일부 항목만 전달한 경우 원본의 나머지 정보가 유지되는지 검증합니다. */
    @Test
    @DisplayName("이름과 전화번호만 수정하면 기존 이메일은 유지된다")
    void update_member_test() {
        // given - 요청과 기존 회원을 별개로 만들어야 실제 변경을 확인할 수 있습니다.
        Member original = existingMember();
        Member request = Member.builder()
                .id(original.getId())
                .name("김라떼")
                .phone("010-1234-5678")
                .build();
        // 현재 서비스는 생략한 이메일도 조회합니다. null은 anyString()과 매칭되지 않습니다.
        when(memberRepository.findByEmail(null)).thenReturn(Optional.empty());
        when(memberRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(memberRepository.findById(request.getId())).thenReturn(Optional.of(original));
        // 요청을 그대로 반환하면 원본의 setter를 빼도 테스트가 통과할 수 있습니다.
        when(memberRepository.save(original)).thenReturn(original);

        // when
        Member result = memberService.updateMember(request);

        // then - 변경된 값과 유지된 값을 함께 봅니다.
        assertAll(
                () -> assertEquals("김라떼", result.getName()),
                () -> assertEquals("010-1234-5678", result.getPhone()),
                () -> assertEquals("lucky@cat.cat", result.getEmail())
        );
        verify(memberRepository).save(original);
    }

    /** 다른 회원이 쓰는 이메일을 입력하면 원본을 찾기 전에 실패합니다. */
    @Test
    @DisplayName("수정할 이메일이 중복되면 회원 정보를 저장하지 않는다")
    void update_member_exists_email_test() {
        // given
        Member request = Member.builder().id(UUID.randomUUID()).email("lucky@cat.cat").build();
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingMember()));

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class,
                () -> memberService.updateMember(request));

        // then
        assertEquals(ExceptionCode.MEMBER_EXISTS, error.getExceptionCode());
        verify(memberRepository).findByEmail(request.getEmail());
        verify(memberRepository, never()).findById(any());
        verify(memberRepository, never()).save(any());
    }

    /** 이메일이 새 값이어도 전화번호가 중복되면 수정을 중단합니다. */
    @Test
    @DisplayName("수정할 전화번호가 중복되면 회원 정보를 저장하지 않는다")
    void update_member_exists_phone_test() {
        // given
        Member request = Member.builder().id(UUID.randomUUID())
                .email("latte@cat.cat").phone("010-0000-0000").build();
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(memberRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(existingMember()));

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class,
                () -> memberService.updateMember(request));

        // then
        assertEquals(ExceptionCode.MEMBER_EXISTS, error.getExceptionCode());
        verify(memberRepository).findByPhone(request.getPhone());
        verify(memberRepository, never()).save(any());
    }

    /** 중복 검사에 성공해도 수정 대상이 없으면 저장할 수 없습니다. */
    @Test
    @DisplayName("존재하지 않는 회원을 수정하면 회원 조회 단계에서 실패한다")
    void update_missing_member() {
        // given
        Member request = existingMember();
        when(memberRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(memberRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(memberRepository.findById(request.getId())).thenReturn(Optional.empty());

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class,
                () -> memberService.updateMember(request));

        // then
        assertEquals(ExceptionCode.MEMBER_NOT_FOUND, error.getExceptionCode());
        verify(memberRepository).findById(request.getId());
        verify(memberRepository, never()).save(any());
    }

    /** 저장소에서 찾은 회원의 정보를 서비스가 그대로 전달하는지 확인합니다. */
    @Test
    @DisplayName("등록된 ID로 조회하면 해당 회원을 반환한다")
    void find_member_test() {
        // given
        Member member = existingMember();
        when(memberRepository.findById(member.getId())).thenReturn(Optional.of(member));

        // when
        Member found = memberService.findMember(member.getId());

        // then
        assertEquals(member.getId(), found.getId());
        assertEquals("김러키", found.getName());
    }

    /** 저장소가 빈 Optional을 반환하면 서비스가 예외로 바꾸어 전달합니다. */
    @Test
    @DisplayName("없는 ID로 회원을 조회하면 예외가 발생한다")
    void find_member_exception_test() {
        // given
        UUID id = UUID.randomUUID();
        when(memberRepository.findById(id)).thenReturn(Optional.empty());

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class, () -> memberService.findMember(id));

        // then
        assertEquals(ExceptionCode.MEMBER_NOT_FOUND, error.getExceptionCode());
    }

    /** 반환값이 없는 메서드에서는 어떤 객체를 삭제해 달라고 요청했는지 검증합니다. */
    @Test
    @DisplayName("회원이 존재하면 조회한 회원의 삭제를 한 번 요청한다")
    void delete_member_test() {
        // given
        Member member = existingMember();
        when(memberRepository.findById(member.getId())).thenReturn(Optional.of(member));

        // when - Mock의 void 메서드는 기본적으로 아무 일도 하지 않습니다.
        memberService.deleteMember(member.getId());

        // then - verify의 기본 호출 횟수는 한 번입니다.
        verify(memberRepository).delete(member);
    }

    /** 삭제 대상 조회가 실패하면 delete를 호출할 수 없습니다. */
    @Test
    @DisplayName("없는 ID로 삭제를 요청하면 예외가 발생하고 삭제는 실행되지 않는다")
    void delete_member_exception_test() {
        // given
        UUID id = UUID.randomUUID();
        when(memberRepository.findById(id)).thenReturn(Optional.empty());

        // when
        BusinessLogicException error = assertThrows(BusinessLogicException.class, () -> memberService.deleteMember(id));

        // then
        assertEquals(ExceptionCode.MEMBER_NOT_FOUND, error.getExceptionCode());
        verify(memberRepository, never()).delete(any());
    }

    /**
     * 실제 DB 없이 이미 가입한 회원을 가정합니다. 호출할 때마다 별도 객체가 만들어집니다.
     *
     * @return ID와 연락처가 있는 회원
     */
    private Member existingMember() {
        return new Member(UUID.randomUUID(), "김러키", "lucky@cat.cat", "010-0000-0000");
    }
}

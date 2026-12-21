package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.exception.BusinessLogicException;
import com.codeit.codeitspringtestexample.exception.ExceptionCode;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * 회원 가입, 수정, 조회, 삭제에 필요한 규칙을 처리합니다.
 * Spring이 관리하는 이 서비스를 외부에서 호출하면 기본적으로 한 트랜잭션 안에서 작업합니다.
 * Mockito로 직접 생성한 서비스에서는 메서드의 분기와 저장소 호출을 검증합니다.
 */
@AllArgsConstructor
@Service
@Transactional
public class MemberService {

    /** 생성자로 전달받습니다. 단위 테스트에서는 이 자리에 Mock을 넣습니다. */
    private final MemberRepository memberRepository;

    /**
     * 이메일과 전화번호를 차례대로 검사하고 두 검사를 모두 통과한 회원을 저장합니다.
     *
     * @param member 가입할 회원 정보
     * @return 저장소가 반환한 회원
     * @throws RuntimeException 이메일 또는 전화번호가 이미 등록되어 있는 경우
     */
    public Member createMember(Member member) {
        // 이메일이 중복되면 예외로 메서드가 끝나므로 전화번호 조회와 저장은 실행되지 않습니다.
        verifyExistsEmail(member.getEmail());
        verifyExistsPhone(member.getPhone());
        return memberRepository.save(member);
    }

    /**
     * 기존 회원에 요청으로 전달된 값을 반영합니다. 바꾸지 않을 항목은 null로 전달합니다.
     * 이 예제는 중복 조회 시 본인도 포함하므로 기존 이메일이나 전화번호를 그대로 보내도 중복으로 판단합니다.
     *
     * @param member 대상 회원의 ID와 변경할 값이 담긴 요청
     * @return 변경을 반영하여 저장한 기존 회원
     * @throws RuntimeException 중복된 정보가 있거나 수정할 회원을 찾지 못한 경우
     */
    public Member updateMember(Member member) {
        // 수업 코드에서는 두 검사를 먼저 합니다. 요청에서 생략한 값도 이 단계에서는 null로 조회합니다.
        verifyExistsEmail(member.getEmail());
        verifyExistsPhone(member.getPhone());

        // 요청 객체와 저장소에서 찾은 원본 객체를 구분해 보세요.
        Member originMember = findVerifiedMember(member.getId());

        // ofNullable은 값이 없으면 빈 Optional을 만듭니다. 이때 ifPresent의 setter는 실행되지 않습니다.
        Optional.ofNullable(member.getName())
                .ifPresent(name -> originMember.setName(name));
        Optional.ofNullable(member.getEmail())
                .ifPresent(email -> originMember.setEmail(email));
        Optional.ofNullable(member.getPhone())
                .ifPresent(phone -> originMember.setPhone(phone));

        // 수정 요청에 빠진 항목이 있어도 원본에는 이전 값이 남습니다.
        return memberRepository.save(originMember);
    }

    /**
     * ID로 회원 한 명을 조회합니다. 읽기 전용 작업임을 Spring에 알립니다.
     *
     * @param id 조회할 회원 ID
     * @return 해당 ID의 회원
     * @throws RuntimeException 회원을 찾지 못한 경우
     */
    @Transactional(readOnly = true)
    public Member findMember(UUID id) {
        return findVerifiedMember(id);
    }

    /**
     * 삭제할 회원이 존재하는지 먼저 확인합니다.
     *
     * @param id 삭제할 회원 ID
     * @throws RuntimeException 회원을 찾지 못한 경우
     */
    public void deleteMember(UUID id) {
        Member findMember = findVerifiedMember(id);
        // 위에서 예외가 발생한 경우 delete 호출 횟수는 0이어야 합니다.
        memberRepository.delete(findMember);
    }

    /**
     * 조회 결과에 회원이 들어 있으면 같은 이메일을 이미 사용 중입니다.
     *
     * @param email 검사할 이메일
     * @throws RuntimeException 이메일이 중복된 경우
     */
    private void verifyExistsEmail(String email) {
        Optional<Member> findMember = memberRepository.findByEmail(email);
        if (findMember.isPresent()) {
            throw new BusinessLogicException(ExceptionCode.MEMBER_EXISTS);
        }
    }

    /**
     * 이메일 검사를 통과한 뒤 전화번호 중복 여부를 확인합니다.
     *
     * @param phone 검사할 전화번호
     * @throws RuntimeException 전화번호가 중복된 경우
     */
    private void verifyExistsPhone(String phone) {
        Optional<Member> findMember = memberRepository.findByPhone(phone);
        if (findMember.isPresent()) {
//            throw new RuntimeException("Phone already exists");
            throw new BusinessLogicException(ExceptionCode.MEMBER_EXISTS);
        }
    }

    /**
     * 수정, 조회, 삭제에서 공통으로 쓰는 회원 조회입니다.
     *
     * @param memberId 찾을 회원 ID
     * @return 저장소에서 찾은 회원
     * @throws RuntimeException 조회 결과가 빈 Optional인 경우
     */
    private Member findVerifiedMember(UUID memberId) {
        return memberRepository.findById(memberId)
//                .orElseThrow(() -> new RuntimeException("Member not found"));
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.MEMBER_NOT_FOUND));
    }
}

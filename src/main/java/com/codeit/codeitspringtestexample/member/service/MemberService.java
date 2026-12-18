package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@Service
public class MemberService {
    private final MemberRepository memberRepository;

    public Member createMember(Member member) {
        // 이메일 검증
        verifyExistsEmail(member.getEmail());
        // 전화번호 검증
        verifyExistsPhone(member.getPhone());
        // 이후 영속화
        Member savedMember = memberRepository.save(member);
        // 반환
        return savedMember;
    }

    public Member updateMember(Member member) {
        // 검증이 필요
        // 새로 변경해야 하는 member의 email, phone이 이미 존재하는 회원이라면
        // 유니크 조건에 해당해 변경이 불가능해야 합니다.
        if(member.getEmail() != null) verifyExistsEmail(member.getEmail());
        if(member.getPhone() != null) verifyExistsPhone(member.getPhone());

        // 검증이 끝났으니, 기존 회원 정보를 불러와야 합니다.
        Member originMember = findVerifiedMember(member.getId());
    }

    private void verifyExistsEmail(String email) {
        Optional<Member> findMember = memberRepository.findByEmail(email);
        if (findMember.isPresent()) {
            throw new RuntimeException("Email already exists");
        }
    }

    private void verifyExistsPhone(String phone) {
        Optional<Member> findMember = memberRepository.findByPhone(phone);
        if(findMember.isPresent()) {
            throw new RuntimeException("Phone already exists");
        }
    }

    private Member findVerifiedMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));
    }

}

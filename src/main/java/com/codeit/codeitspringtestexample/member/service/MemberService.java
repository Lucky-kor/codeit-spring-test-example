package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@Service
@Transactional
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
        verifyExistsEmail(member.getEmail());
        verifyExistsPhone(member.getPhone());

        // 검증이 끝났으니, 기존 회원 정보를 불러와야 합니다.
        Member originMember = findVerifiedMember(member.getId());

        // 이름, 이메일, 전화번호 중 변경된 것만 반영해야 함
        // 변경하지 않아야 하는 데이터는 member에 null로 들어와 있을 것
        Optional.ofNullable(member.getName())
                .ifPresent(name -> originMember.setName(name));
        Optional.ofNullable(member.getEmail())
                .ifPresent(email -> originMember.setEmail(email));
        Optional.ofNullable(member.getPhone())
                .ifPresent(phone -> originMember.setPhone(phone));

        // 위까지 도달했다면 변경된 회원 정보가 originMember에 반영되어 있다.
        // 이제 영속화 하고 반환
        return memberRepository.save(originMember);
    }

    @Transactional(readOnly = true)
    public Member findMember(UUID id) {
        return findVerifiedMember(id);
    }

    public void deleteMember(UUID id) {
        Member findMember = findVerifiedMember(id);
        memberRepository.delete(findMember);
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

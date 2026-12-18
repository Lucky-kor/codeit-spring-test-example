package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.repository.MemberRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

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

}

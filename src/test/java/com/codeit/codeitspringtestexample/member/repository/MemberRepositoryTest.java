package com.codeit.codeitspringtestexample.member.repository;

import com.codeit.codeitspringtestexample.member.entity.Member;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

//import static org.hamcrest.MatcherAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class MemberRepositoryTest {
    @Autowired
    MemberRepository memberRepository;

    @Test
    @DisplayName("이메일로 회원을 조회할 수 있습니다.")
    void find_by_Email_should_return_member_if_exists() {
        // given
        Member member = Member.builder()
                .name("김러키")
                .email("test@test.com")
                .phone("010-1111-2222")
                .build();
        memberRepository.save(member);
        // when
        Optional<Member> findMember = memberRepository.findByEmail(member.getEmail());
        // then
        assertTrue(findMember.isPresent());
        assertEquals("test@test.com", findMember.get().getEmail());
    }

    @Test
    @DisplayName("findAll은 2명 이상의 회원을 반환해야 합니다.")
    void findAll_should_return_member_if_exists() {
        // given
        memberRepository.save(
                Member.builder()
                        .name("김러키")
                        .email("test@test.com")
                        .phone("010-1111-2222")
                        .build()
        );
        memberRepository.save(
                Member.builder()
                        .name("김라떼")
                        .email("test1@test.com")
                        .phone("010-2222-2222")
                        .build()
        );
        // when
        List<Member> findMembers = memberRepository.findAll();
        // then
        assertEquals(2, findMembers.size());
//        assertThat(findMembers)
//                .extracting("email")
//                .containsExactlyInAnyOrder("test@test.com", "test1@test.com");
    }
}
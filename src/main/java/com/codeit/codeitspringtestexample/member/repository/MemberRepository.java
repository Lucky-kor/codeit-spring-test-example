package com.codeit.codeitspringtestexample.member.repository;

import com.codeit.codeitspringtestexample.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * 회원을 저장하고 조회합니다. 타입 인자 두 개는 각각 엔티티와 기본 키의 타입입니다.
 * {@code save}, {@code findById}, {@code findAll}, {@code delete}는 상속받습니다.
 * 아래 두 메서드의 조회 조건은 Spring Data JPA가 이름에서 읽어 냅니다.
 */
public interface MemberRepository extends JpaRepository<Member, UUID> {

    /**
     * {@code findBy} 뒤의 Email은 {@link Member}의 email 필드에 대응합니다.
     *
     * @param email 찾으려는 이메일 주소
     * @return 이메일이 일치하는 회원이 있으면 해당 회원, 없으면 빈 Optional
     */
    Optional<Member> findByEmail(String email);

    /**
     * 전화번호가 이미 등록되어 있는지 확인할 때 사용합니다.
     *
     * @param phone 찾으려는 전화번호
     * @return 전화번호가 일치하는 회원이 있으면 해당 회원, 없으면 빈 Optional
     */
    Optional<Member> findByPhone(String phone);
}

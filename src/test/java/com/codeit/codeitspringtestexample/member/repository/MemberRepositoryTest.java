package com.codeit.codeitspringtestexample.member.repository;

import com.codeit.codeitspringtestexample.member.entity.Member;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JPA에 필요한 부분을 실행하고 실제 저장소가 H2에서 읽고 쓴 결과를 확인합니다.
 * {@code @DataJpaTest}는 각 테스트가 끝나면 기본적으로 해당 트랜잭션을 롤백합니다.
 * 그래서 같은 이메일을 쓰는 테스트들을 하나씩 실행해도, 함께 실행해도 결과가 같습니다.
 */
@DataJpaTest
class MemberRepositoryTest {

    /** Spring Data JPA가 구현한 실제 저장소입니다. */
    @Autowired
    private MemberRepository memberRepository;

    /** SQL 실행 시점과 1차 캐시의 영향을 직접 확인할 때 사용합니다. */
    @Autowired
    private EntityManager entityManager;

    /** 저장 직후의 객체와 DB에서 다시 읽은 객체를 구분합니다. */
    @Test
    @DisplayName("새 회원을 저장하면 UUID가 생기고 그 ID로 다시 조회할 수 있다")
    void save_and_find_by_id() {
        // given - @GeneratedValue가 있으므로 빌더에서 ID를 지정하지 않습니다.
        Member member = newMember("김러키", "test@test.com", "010-1111-2222");
        assertNull(member.getId());

        // when - 쓰기를 먼저 반영한 다음 1차 캐시를 비워 SELECT를 관찰합니다.
        Member saved = memberRepository.save(member);
        assertNotNull(saved.getId());
        entityManager.flush(); // 대기 중인 SQL을 실행합니다. 커밋은 하지 않습니다.
        entityManager.clear(); // 기존 객체를 영속성 컨텍스트에서 분리합니다.
        Member found = memberRepository.findById(saved.getId()).orElseThrow();

        // then - 같은 행을 읽었지만 자바 객체는 새로 만들어졌습니다.
        assertNotSame(saved, found);
        assertEquals("김러키", found.getName());
        assertEquals("test@test.com", found.getEmail());
    }

    /** 저장한 이메일로 검색하면 해당 회원을 담은 Optional을 받습니다. */
    @Test
    @DisplayName("등록한 이메일로 회원을 찾을 수 있다")
    void find_by_Email_should_return_member_if_exists() {
        // given
        Member saved = memberRepository.save(newMember("김러키", "test@test.com", "010-1111-2222"));

        // when - 이 예제에서는 조회 전에 JPA가 필요한 INSERT를 실행합니다.
        Optional<Member> found = memberRepository.findByEmail("test@test.com");

        // then - 값의 존재와 어떤 회원인지 모두 확인합니다.
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.orElseThrow().getId());
    }

    /** 다른 회원이 있어도 검색 조건을 만족하는 회원이 없으면 빈 결과를 반환합니다. */
    @Test
    @DisplayName("등록하지 않은 이메일로 조회하면 빈 Optional을 받는다")
    void find_by_unknown_email() {
        // given - 테이블에 한 명이 있어야 잘못된 전체 조회도 구별할 수 있습니다.
        memberRepository.save(newMember("김러키", "test@test.com", "010-1111-2222"));

        // when
        Optional<Member> found = memberRepository.findByEmail("unknown@test.com");

        // then
        assertTrue(found.isEmpty());
    }

    /** 두 회원 중 전화번호가 일치하는 한 사람을 구별하는지 확인합니다. */
    @Test
    @DisplayName("전화번호로 두 번째 회원의 이메일을 찾는다")
    void find_by_phone() {
        // given
        memberRepository.save(newMember("김러키", "test@test.com", "010-1111-2222"));
        memberRepository.save(newMember("김라떼", "test1@test.com", "010-2222-2222"));

        // when
        Member found = memberRepository.findByPhone("010-2222-2222").orElseThrow();

        // then
        assertEquals("test1@test.com", found.getEmail());
    }

    /** 정렬 조건이 없으므로 조회 순서에 기대지 않고 구성원을 검증합니다. */
    @Test
    @DisplayName("두 명을 저장하면 전체 목록에 두 회원이 정확히 한 번씩 포함된다")
    void findAll_should_return_member_if_exists() {
        // given
        memberRepository.save(newMember("김러키", "test@test.com", "010-1111-2222"));
        memberRepository.save(newMember("김라떼", "test1@test.com", "010-2222-2222"));

        // when
        List<Member> members = memberRepository.findAll();

        // then - 조회한 모든 회원은 앞서서 추가한 2명의 데이터만 반환해야 합니다.
        assertEquals(2, members.size());
        // then - 수업에서 사용한 AssertJ로 목록에서 이메일만 꺼내 순서와 무관하게 비교합니다.
        // 기존의 갯수만 비교하는 형태만 사용하셔도 됩니다. 필요에 따라 필드까지 검증해야 할 때만 사용합니다.
        assertThat(members).extracting(Member::getEmail)
                .containsExactlyInAnyOrder("test@test.com", "test1@test.com");
    }

    /** 서비스를 거치지 않고 저장할 때도 DB가 이메일 중복을 막는지 확인합니다. */
    @Test
    @DisplayName("전화번호가 달라도 같은 이메일을 두 번 저장하면 DB 제약을 위반한다")
    void duplicate_email_fails_on_flush() {
        // given - 첫 번째 INSERT를 마치고 두 번째 회원은 이메일만 같게 만듭니다.
        memberRepository.saveAndFlush(newMember("김러키", "test@test.com", "010-1111-2222"));
        Member duplicate = newMember("김라떼", "test@test.com", "010-2222-2222");

        // when + then - save만 호출하면 INSERT 전에 롤백될 수 있어 여기서 SQL 실행까지 요청합니다.
        assertThrows(DataIntegrityViolationException.class,
                () -> memberRepository.saveAndFlush(duplicate));
    }

    /**
     * 테스트마다 독립적으로 사용할 회원 한 명을 만듭니다. 저장 시점은 각 테스트에서 정합니다.
     *
     * @param name 이름
     * @param email 조회와 중복 검사에 사용할 이메일
     * @param phone 조회와 중복 검사에 사용할 전화번호
     * @return 아직 ID가 없는 회원
     */
    private Member newMember(String name, String email, String phone) {
        return Member.builder().name(name).email(email).phone(phone).build();
    }
}

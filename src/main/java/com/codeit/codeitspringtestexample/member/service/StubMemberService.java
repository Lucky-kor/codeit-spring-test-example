package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;

import java.util.UUID;

/**
 * 저장소 없이 가입 결과를 돌려주는 수업용 스텁입니다.
 * 직접 만든 대역과 Mockito의 {@code thenReturn}을 비교할 때 사용합니다.
 * Spring에 서비스로 등록하지 않아 실제 회원 가입에는 관여하지 않습니다.
 */
public class StubMemberService {

    /**
     * 호출할 때마다 ID만 새로 만들고 나머지 정보는 미리 정한 값으로 채웁니다.
     *
     * @param member 가입 요청. 이 스텁은 요청 내용을 사용하지 않습니다.
     * @return 저장된 회원을 흉내 낸 객체
     */
    public Member createMember(Member member) {
        return new Member(UUID.randomUUID(), "김러키", "cat@cat.cat", "010-1111-1111");
    }
}

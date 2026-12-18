package com.codeit.codeitspringtestexample.member.service;

import com.codeit.codeitspringtestexample.member.entity.Member;

import java.util.UUID;

public class StubMemberService {
    public Member createMember(Member member) {
        return new Member(UUID.randomUUID(), "김러키", "cat@cat.cat", "010-1111-1111");
    }
}

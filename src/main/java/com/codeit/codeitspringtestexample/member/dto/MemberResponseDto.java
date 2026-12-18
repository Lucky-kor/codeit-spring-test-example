package com.codeit.codeitspringtestexample.member.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

/**
 * 회원 정보를 응답 본문에 담을 때 사용할 DTO입니다.
 * 현재 가입 API는 Location 헤더만 보내므로 이 DTO를 사용하지 않습니다.
 */
@Builder
@Getter
public class MemberResponseDto {

    /** 저장 시 부여된 회원 식별자입니다. 엔티티와 같은 UUID 타입을 사용합니다. */
    private UUID id;

    /** 회원의 이름입니다. */
    private String name;

    /** 가입할 때 등록한 이메일입니다. */
    private String email;

    /** 회원의 연락처입니다. */
    private String phone;
}

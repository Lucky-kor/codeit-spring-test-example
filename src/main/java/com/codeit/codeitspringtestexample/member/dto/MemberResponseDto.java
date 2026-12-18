package com.codeit.codeitspringtestexample.member.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class MemberResponseDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
}

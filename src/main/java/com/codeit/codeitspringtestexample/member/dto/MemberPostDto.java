package com.codeit.codeitspringtestexample.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원 가입 요청의 본문을 담습니다. 서버에서 발급하는 ID는 요청에 포함하지 않습니다.
 * 컨트롤러의 {@code @Valid}가 아래 조건을 검사하고, 중복 여부는 서비스가 검사합니다.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class MemberPostDto {

    /** 이름을 생략하거나 공백만 입력할 수 없습니다. */
    @NotBlank(message = "이름은 공백일 수 없습니다.")
    private String name;

    /** 값이 있어야 하고 이메일 형식도 만족해야 합니다. */
    @NotBlank
    @Email
    private String email;

    /** 필수 입력값이며 010 뒤에 네 자리 숫자 두 묶음을 붙입니다. */
    @NotBlank
    @Pattern(regexp = "^010-\\d{4}-\\d{4}$")
    private String phone;
}

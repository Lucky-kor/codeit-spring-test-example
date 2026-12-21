package com.codeit.codeitspringtestexample.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 수정 요청의 본문입니다. 대상 ID는 URL에 있으므로 여기에는 넣지 않습니다.
 * 현재 API는 세 필드를 모두 필수로 검사합니다. 서비스만 직접 호출하는 단위 테스트와 비교하세요.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class MemberPatchDto {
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

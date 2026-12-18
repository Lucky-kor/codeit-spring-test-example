package com.codeit.codeitspringtestexample.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class MemberPostDto {
    @NotBlank(message = "이름은 공백이 아니여야 합니다.")
    private String name;

    @NotBlank
    @Email
    private String email;

    @Pattern(regexp =
            "^010-\\d{4}-\\d{4}$")
    private String phone;
}

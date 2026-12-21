package com.codeit.codeitspringtestexample.tdd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 비밀번호 한 개에서 조건 하나씩만 바꿔 검사합니다.
 * 각 테스트가 실패하면 어떤 규칙을 살펴봐야 할지 표시 이름에서 찾아보세요.
 * 이 예제는 순수 자바 코드라 Spring을 실행할 필요가 없습니다.
 */
class PasswordValidatorTest {

    /** 모든 테스트에서 같은 검증 규칙을 사용하고 입력은 메서드마다 따로 정합니다. */
    private final PasswordValidator validator = new PasswordValidator();

    /** 수업에서 쓴 Executable은 JUnit이 나중에 실행할 코드 한 덩어리입니다. */
    @Test
    @DisplayName("모든 조건을 만족하는 비밀번호는 통과한다")
    void validatePasswordAllCriteria() {
        // given - 대문자, 소문자, 숫자, 허용한 특수문자가 모두 있습니다.
        String password = "!Abcd1234";

        // when - 이 줄에서는 검증을 실행하지 않고 실행할 동작만 담습니다.
        Executable check = () -> validator.validate(password);

        // then - 이때 JUnit이 동작을 실행하고 예외가 없는지 확인합니다.
        assertDoesNotThrow(check);
    }

    /** 정상 예시의 느낌표만 숫자로 바꿔 길이를 유지했습니다. */
    @Test
    @DisplayName("특수문자가 하나도 없으면 거절한다")
    void validatePasswordWithoutSpecialCharacter() {
        // when + then - 아래부터는 실행할 코드를 람다로 바로 전달합니다.
        assertThrows(IllegalArgumentException.class, () -> validator.validate("0Abcd1234"));
    }

    /** 특수문자가 있어도 숫자가 없으면 실패해야 합니다. */
    @Test
    @DisplayName("숫자가 없으면 거절한다")
    void rejectMissingDigit() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("!Abcdefgh"));
    }

    /** A만 소문자로 바꿔 대문자 검사만 실패하도록 만듭니다. */
    @Test
    @DisplayName("대문자가 없으면 거절한다")
    void rejectMissingUppercase() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("!abcd1234"));
    }

    /** 영문자를 모두 대문자로 작성해 소문자 규칙을 확인합니다. */
    @Test
    @DisplayName("소문자가 없으면 거절한다")
    void rejectMissingLowercase() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("!ABCD1234"));
    }

    /** 허용한 느낌표도 포함해 특수문자가 없어서 실패하는 경우와 구분합니다. */
    @Test
    @DisplayName("허용한 특수문자가 있어도 #이 섞이면 거절한다")
    void rejectDisallowedCharacter() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("!Abcd123#"));
    }

    /** 최소 길이보다 한 글자 짧습니다. */
    @Test
    @DisplayName("7자는 거절한다")
    void rejectSevenCharacters() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("Abc123~"));
    }

    /** 최소 길이를 포함하는지 확인하고 물결표도 허용되는지 봅니다. */
    @Test
    @DisplayName("8자는 통과한다")
    void acceptEightCharacters() {
        assertDoesNotThrow(() -> validator.validate("Abcd123~"));
    }

    /** 최대 길이도 유효하며 골뱅이 기호를 사용할 수 있습니다. */
    @Test
    @DisplayName("20자는 통과한다")
    void acceptTwentyCharacters() {
        // Abc와 @ 사이에 숫자 16개가 있습니다.
        assertDoesNotThrow(() -> validator.validate("Abc1234567890123456@"));
    }

    /** 정상적인 20자 예시에 숫자 하나를 더합니다. */
    @Test
    @DisplayName("21자는 거절한다")
    void rejectTwentyOneCharacters() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("Abc12345678901234567@"));
    }

    /** 입력 자체가 없는 경우도 다른 잘못된 비밀번호와 같은 예외로 알려야 합니다. */
    @Test
    @DisplayName("비밀번호가 null이면 IllegalArgumentException이 발생한다")
    void rejectNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }
}

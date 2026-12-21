package com.codeit.codeitspringtestexample.member.controller;

import com.codeit.codeitspringtestexample.member.dto.MemberPatchDto;
import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.dto.MemberResponseDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.mapper.MemberMapper;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

/**
 * 회원 API의 진입점입니다. 요청 본문은 DTO로, 경로의 회원 ID는 문자열로 받습니다.
 * 슬라이스 테스트에서는 서비스와 매퍼를 Mock으로 바꾸고, 전체 흐름 테스트에서는 둘 다 실제로 실행합니다.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/members")
@Validated
@Slf4j
public class MemberController {

    /** 중복 검사와 회원 저장을 담당합니다. */
    private final MemberService memberService;

    /** 요청 DTO의 정보를 서비스가 사용할 회원 객체에 옮깁니다. */
    private final MemberMapper memberMapper;

    /**
     * 요청 본문을 DTO로 읽고 유효성 검사를 통과한 회원을 등록합니다.
     *
     * @param dto 이름, 이메일, 전화번호가 담긴 가입 요청
     * @return 본문 없이 새 회원의 주소를 Location 헤더에 담은 201 Created 응답
     */
    @PostMapping
    public ResponseEntity<Void> postMember(@Valid @RequestBody MemberPostDto dto) {
        // 잘못된 본문은 메서드 진입 전에 거절됩니다. 이름이나 연락처는 로그에 넣지 않습니다.
        log.debug("[MEMBER-POST] 회원 가입 요청");
        // @RequestBody와 @Valid가 처리된 뒤에 이 메서드가 시작됩니다.
        Member member = memberMapper.memberPostDtoToMember(dto);
        Member savedMember = memberService.createMember(member);

        // 가입 요청에는 ID가 없으므로 저장된 회원의 ID로 주소를 만듭니다.
        URI location = URI.create("/members/" + savedMember.getId());

        // DEBUG 수준에서 응답 상태와 발급된 ID를 함께 확인할 수 있습니다.
        log.debug("[MEMBER-POST] response status=201, memberId={}", savedMember.getId());
        return ResponseEntity.created(location).build();
    }

    /**
     * 경로의 ID와 본문에 담긴 수정 내용을 합쳐 서비스에 전달합니다.
     *
     * @param memberId 수정할 회원의 UUID 문자열
     * @param dto 이번 실습에서 이름, 이메일, 전화번호를 모두 담는 수정 요청
     * @return 수정된 정보와 200 응답
     */
    @PatchMapping("/{member-id}")
    public ResponseEntity<MemberResponseDto> patchMember(
            @NotBlank @PathVariable("member-id") String memberId,
            @Valid @RequestBody MemberPatchDto dto) {
        // @NotBlank는 문자열의 공백을 검사합니다. UUID 변환은 별도 단계입니다.
        UUID id = UUID.fromString(memberId);
        log.debug("[MEMBER-PATCH] 회원 수정 요청, memberId={}", id);

        // 본문에는 ID가 없으므로 경로에서 읽은 값을 직접 넣어 줍니다.
        Member member = memberMapper.memberPatchDtoToMember(dto);
        member.setId(id);
        Member updatedMember = memberService.updateMember(member);
        return ResponseEntity.ok(memberMapper.memberToMemberResponseDto(updatedMember));
    }

    /**
     * 회원 한 명을 조회합니다. 없는 회원이면 전역 예외 처리기가 404를 반환합니다.
     *
     * @param memberId 조회할 회원의 UUID 문자열
     * @return 회원 정보가 담긴 200 응답
     */
    @GetMapping("/{member-id}")
    public ResponseEntity<MemberResponseDto> getMember(@NotBlank @PathVariable("member-id") String memberId) {
        UUID id = UUID.fromString(memberId);
        log.debug("[MEMBER-GET] 회원 조회 요청, memberId={}", id);
        Member found = memberService.findMember(id);
        // 조회가 실패하면 다음 줄의 매퍼를 호출하지 않습니다.
        return ResponseEntity.ok(memberMapper.memberToMemberResponseDto(found));
    }

    /**
     * 회원을 삭제합니다. 같은 주소로 다시 삭제하면 회원을 찾을 수 없습니다.
     *
     * @param memberId 삭제할 회원의 UUID 문자열
     * @return 본문 없는 204 응답
     */
    @DeleteMapping("/{member-id}")
    public ResponseEntity<Void> deleteMember(@NotBlank @PathVariable("member-id") String memberId) {
        UUID id = UUID.fromString(memberId);
        log.debug("[MEMBER-DELETE] 회원 삭제 요청, memberId={}", id);
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}

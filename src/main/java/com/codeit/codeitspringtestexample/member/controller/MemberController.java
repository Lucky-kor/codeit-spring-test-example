package com.codeit.codeitspringtestexample.member.controller;

import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.mapper.MemberMapper;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * 회원 HTTP 요청의 진입점입니다. 이번 수업에서는 {@code POST /members}까지 연결했습니다.
 * 아래 수정, 조회, 삭제 메서드에는 아직 요청 경로를 지정하지 않았습니다.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/members")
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
        // @RequestBody와 @Valid가 처리된 뒤에 이 메서드가 시작됩니다.
        Member member = memberMapper.memberPostDtoToMember(dto);
        Member savedMember = memberService.createMember(member);

        // 가입 요청에는 ID가 없으므로 저장된 회원의 ID로 주소를 만듭니다.
        URI location = URI.create("/members/" + savedMember.getId());
        return ResponseEntity.created(location).build();
    }

    /**
     * 다음 수업에서 회원 수정 요청을 연결할 자리입니다.
     * @return 아직 구현 전이므로 null
     */
    public ResponseEntity<?> patchMember() {
        return null;
    }

    /**
     * 다음 수업에서 회원 조회 요청을 연결할 자리입니다.
     * @return 아직 구현 전이므로 null
     */
    public ResponseEntity<?> getMember() {
        return null;
    }

    /**
     * 다음 수업에서 회원 삭제 요청을 연결할 자리입니다.
     * @return 아직 구현 전이므로 null
     */
    public ResponseEntity<?> deleteMember() {
        return null;
    }
}
